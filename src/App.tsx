import React, { useCallback, useState } from 'react';
import {
  Crown,
  KeyRound,
  Lock,
  Play,
  RotateCcw,
  Volume2,
  VolumeX,
  X,
} from 'lucide-react';
import { ClubSelectionView } from './components/ClubSelectionView';
import { CompetitionsView } from './components/CompetitionsView';
import { DashboardView } from './components/DashboardView';
import { ErrorBoundary } from './components/ErrorBoundary';
import { LiveMatchModal } from './components/LiveMatchModal';
import { OwnerConsoleView } from './components/OwnerConsoleView';
import { OfflineIndicator, PWAInstallButton } from './components/PWAInstallButton';
import { SquadTacticsView } from './components/SquadTacticsView';
import { StadiumView } from './components/StadiumView';
import { TransfersView } from './components/TransfersView';
import { LEAGUES } from './data/leaguesAndClubs';
import {
  CareerState,
  ClubTemplate,
  Fixture,
  LeagueTemplate,
  NavTab,
  Player,
} from './types/game';
import {
  advanceSeason,
  applyFixtureToStandings,
  computeTeamRatings,
  createNewCareer,
  formatEuro,
  getStadiumCapacity,
  simulateAiMatch,
  simulateUserMatchInstant,
} from './utils/engine';
import { soundFx } from './utils/sound';

const OWNER_EMAIL = 'anugerahuggah3@gmail.com';
const LOCAL_STORAGE_KEY = 'zuya_fm_career_v1';
const LOCAL_OWNER_KEY = 'zuya_fm_owner_v1';

interface OwnerVerifyModalProps {
  onClose: () => void;
  onVerified: () => void;
}

const OwnerVerifyModal: React.FC<OwnerVerifyModalProps> = ({ onClose, onVerified }) => {
  const [emailInput, setEmailInput] = useState('');
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (emailInput.trim().toLowerCase() === OWNER_EMAIL) {
      onVerified();
    } else {
      setErrorMsg('Email does not match the registered Owner account.');
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-md rounded-2xl bg-[#121C25] border border-amber-500/35 p-6 space-y-5 shadow-2xl">
        <div className="flex items-start justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-amber-500/15 border border-amber-500/30 flex items-center justify-center text-amber-400 shrink-0">
              <Crown className="w-5 h-5" />
            </div>
            <div>
              <h2 className="font-display text-lg font-bold text-white">
                Owner Verification
              </h2>
              <p className="text-xs text-slate-400">
                Enter the owner email to unlock Unlimited Euro and Admin Console.
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="text-slate-400 hover:text-white p-1"
            aria-label="Close modal"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-1.5">
            <label htmlFor="owner-email-input" className="block text-xs font-medium text-slate-300">
              Owner Email
            </label>
            <input
              id="owner-email-input"
              type="email"
              value={emailInput}
              onChange={(e) => {
                setEmailInput(e.target.value);
                setErrorMsg(null);
              }}
              placeholder="Enter owner email..."
              autoFocus
              required
              className="w-full px-3.5 py-2.5 rounded-lg bg-[#0B1218] border border-white/15 focus:border-amber-400 focus:outline-none text-sm text-white placeholder:text-slate-500"
            />
          </div>

          {errorMsg && (
            <p className="text-xs text-rose-400 font-medium">{errorMsg}</p>
          )}

          <div className="flex items-center justify-end gap-2.5 pt-1">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 rounded-lg border border-white/10 text-xs font-semibold text-slate-300 hover:text-white hover:bg-white/5 transition-colors"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-amber-500 hover:bg-amber-400 text-slate-950 text-xs font-bold transition-colors"
            >
              <Crown className="w-3.5 h-3.5" />
              Unlock Owner Mode
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

function ManagerApp() {
  const [isOwner, setIsOwner] = useState<boolean>(() => {
    try {
      return localStorage.getItem(LOCAL_OWNER_KEY) === 'true';
    } catch {
      return false;
    }
  });
  const [career, setCareer] = useState<CareerState | null>(() => {
    try {
      const raw = localStorage.getItem(LOCAL_STORAGE_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw) as CareerState;
      const ownerActive = localStorage.getItem(LOCAL_OWNER_KEY) === 'true';
      if (ownerActive) {
        return {
          ...parsed,
          infiniteEuro: parsed.infiniteEuro ?? true,
          ownerFreeTransfers: parsed.ownerFreeTransfers ?? true,
        };
      }
      return parsed;
    } catch {
      return null;
    }
  });
  const [showClubPicker, setShowClubPicker] = useState(() => {
    try {
      return !localStorage.getItem(LOCAL_STORAGE_KEY);
    } catch {
      return true;
    }
  });
  const [showOwnerModal, setShowOwnerModal] = useState(false);
  const [activeTab, setActiveTab] = useState<NavTab>('dashboard');
  const [liveFixture, setLiveFixture] = useState<Fixture | null>(null);
  const [muted, setMuted] = useState(false);
  const [toastMsg, setToastMsg] = useState<string | null>(null);

  const showToast = useCallback((msg: string) => {
    setToastMsg(msg);
    setTimeout(() => setToastMsg(null), 2800);
  }, []);

  const persistCareer = useCallback((nextCareer: CareerState) => {
    setCareer(nextCareer);
    try {
      localStorage.setItem(LOCAL_STORAGE_KEY, JSON.stringify(nextCareer));
    } catch {
      // ignore storage quota
    }
  }, []);

  const handleOwnerVerified = () => {
    setIsOwner(true);
    try {
      localStorage.setItem(LOCAL_OWNER_KEY, 'true');
    } catch {
      // ignore
    }
    if (career) {
      persistCareer({
        ...career,
        infiniteEuro: true,
        ownerFreeTransfers: true,
        budgetEuro: 999999999999,
      });
    }
    setShowOwnerModal(false);
    showToast('Owner Verified! Unlimited Euro & Admin Console unlocked.');
  };

  const handleLockOwner = () => {
    setIsOwner(false);
    try {
      localStorage.removeItem(LOCAL_OWNER_KEY);
    } catch {
      // ignore
    }
    if (career) {
      persistCareer({
        ...career,
        infiniteEuro: false,
        ownerFreeTransfers: false,
        ownerVictoryBoost: false,
      });
    }
    if (activeTab === 'owner') setActiveTab('dashboard');
    showToast('Owner Mode locked');
  };

  const handleSelectClub = (league: LeagueTemplate, club: ClubTemplate) => {
    const newCareer = createNewCareer(league, club, isOwner);
    persistCareer(newCareer);
    setShowClubPicker(false);
    setActiveTab('dashboard');
    showToast(`Appointed Manager of ${club.name}!`);
  };

  const finalizeMatchday = useCallback(
    (
      userFinishedFixture: Fixture,
      goalScorerIds: string[],
      assistPlayerIds: string[]
    ) => {
      if (!career) return;

      const md = career.currentMatchday;
      const leagueTemplate = LEAGUES.find((l) => l.id === career.leagueId);
      const clubTemplate = leagueTemplate?.clubs.find((c) => c.id === career.clubId);

      let nextStandings = [...career.standings];
      const nextFixtures = career.fixtures.map((fix) => {
        if (fix.matchday !== md) return fix;
        if (fix.id === userFinishedFixture.id) {
          nextStandings = applyFixtureToStandings(nextStandings, userFinishedFixture);
          return userFinishedFixture;
        }
        const homeRating =
          career.standings.find((s) => s.clubId === fix.homeClubId)?.rating || 78;
        const awayRating =
          career.standings.find((s) => s.clubId === fix.awayClubId)?.rating || 78;
        const aiResult = simulateAiMatch(fix, homeRating, awayRating);
        nextStandings = applyFixtureToStandings(nextStandings, aiResult);
        return aiResult;
      });

      const userIsHome = userFinishedFixture.homeClubId === career.clubId;
      const userGoals = userIsHome
        ? userFinishedFixture.homeGoals
        : userFinishedFixture.awayGoals;
      const oppGoals = userIsHome
        ? userFinishedFixture.awayGoals
        : userFinishedFixture.homeGoals;
      const won = userGoals > oppGoals;
      const drew = userGoals === oppGoals;

      const capacity = getStadiumCapacity(clubTemplate?.baseCapacity || 45000, career.stadiumLevel);
      const ticketIncome = userIsHome ? capacity * (38 + career.stadiumLevel * 5) : 0;
      const sponsorIncome = 1200000 + career.sponsorLevel * 950000;
      const winBonus = won ? 1800000 : drew ? 650000 : 0;
      const totalWages = career.squad.reduce((sum, p) => sum + p.wage, 0);
      const netCash = ticketIncome + sponsorIncome + winBonus - totalWages;

      const scorerCounts: Record<string, number> = {};
      goalScorerIds.forEach((id) => {
        scorerCounts[id] = (scorerCounts[id] || 0) + 1;
      });
      const assistCounts: Record<string, number> = {};
      assistPlayerIds.forEach((id) => {
        assistCounts[id] = (assistCounts[id] || 0) + 1;
      });

      const staminaRecovery = 6 + career.medicalLevel * 2;
      const nextSquad = career.squad.map((p) => {
        const isStarter = career.starterIds.includes(p.id);
        const nextStamina = isStarter
          ? Math.max(35, p.stamina - 14 + Math.floor(staminaRecovery / 2))
          : Math.min(100, p.stamina + staminaRecovery);
        const moraleDelta = won ? 4 : drew ? 1 : -3;
        return {
          ...p,
          goals: p.goals + (scorerCounts[p.id] || 0),
          assists: p.assists + (assistCounts[p.id] || 0),
          stamina: nextStamina,
          morale: Math.min(100, Math.max(40, p.morale + moraleDelta)),
        };
      });

      const nextBudget = career.infiniteEuro
        ? 999999999999
        : Math.max(0, career.budgetEuro + netCash);

      const nextCareer: CareerState = {
        ...career,
        currentMatchday: md + 1,
        budgetEuro: nextBudget,
        squad: nextSquad,
        standings: nextStandings,
        fixtures: nextFixtures,
        recentFinances: [
          {
            id: `md_fin_${md}_${Date.now()}`,
            label: `Matchday ${md} Net (${userFinishedFixture.homeShort} ${userFinishedFixture.homeGoals}-${userFinishedFixture.awayGoals} ${userFinishedFixture.awayShort})`,
            amount: netCash,
            matchday: md,
          },
          ...career.recentFinances.slice(0, 14),
        ],
      };

      persistCareer(nextCareer);
      setLiveFixture(null);
      showToast(
        `Full Time: ${userFinishedFixture.homeName} ${userFinishedFixture.homeGoals} - ${userFinishedFixture.awayGoals} ${userFinishedFixture.awayName}`
      );
    },
    [career, persistCareer, showToast]
  );

  const handleOpenLiveMatch = () => {
    if (!career) return;
    if (career.currentMatchday > career.totalMatchdays) {
      const nextSeasonCareer = advanceSeason(career);
      persistCareer(nextSeasonCareer);
      showToast(`Season ${nextSeasonCareer.season} Kick-off!`);
      return;
    }
    const nextFix = career.fixtures.find(
      (f) =>
        f.matchday === career.currentMatchday &&
        (f.homeClubId === career.clubId || f.awayClubId === career.clubId)
    );
    if (nextFix) {
      setLiveFixture(nextFix);
    }
  };

  const handleQuickSimMatchday = (forceWin = false) => {
    if (!career) return;
    const nextFix = career.fixtures.find(
      (f) =>
        f.matchday === career.currentMatchday &&
        (f.homeClubId === career.clubId || f.awayClubId === career.clubId)
    );
    if (!nextFix) return;
    const userIsHome = nextFix.homeClubId === career.clubId;
    const oppId = userIsHome ? nextFix.awayClubId : nextFix.homeClubId;
    const oppRating = career.standings.find((s) => s.clubId === oppId)?.rating || 80;
    const ratings = computeTeamRatings(career.squad, career.starterIds, career.formation);
    const starters = career.starterIds
      .map((id) => career.squad.find((p) => p.id === id))
      .filter((p): p is Player => Boolean(p));

    if (forceWin && isOwner) {
      const topFwd = starters.find((p) => p.position === 'FWD') || starters[0];
      const forcedFixture: Fixture = {
        ...nextFix,
        homeGoals: userIsHome ? 5 : 0,
        awayGoals: userIsHome ? 0 : 5,
        played: true,
        events: [],
      };
      finalizeMatchday(forcedFixture, topFwd ? [topFwd.id, topFwd.id] : [], []);
      return;
    }

    const sim = simulateUserMatchInstant(
      nextFix,
      userIsHome,
      ratings.overall,
      oppRating,
      career.mentality,
      starters,
      isOwner && career.ownerVictoryBoost
    );
    finalizeMatchday(sim.finishedFixture, sim.goalScorerIds, sim.assistPlayerIds);
  };

  const handleSignPlayer = (player: Player, fee: number) => {
    if (!career) return;
    const signed: Player = {
      ...player,
      clubId: career.clubId,
      stamina: 100,
      morale: 95,
    };
    const nextBudget = career.infiniteEuro ? career.budgetEuro : Math.max(0, career.budgetEuro - fee);
    persistCareer({
      ...career,
      budgetEuro: nextBudget,
      squad: [signed, ...career.squad],
      benchIds: [signed.id, ...career.benchIds],
      marketPool: career.marketPool.filter((m) => m.id !== player.id),
      recentFinances: [
        {
          id: `buy_${player.id}_${Date.now()}`,
          label: `Signed ${player.name}`,
          amount: -fee,
          matchday: career.currentMatchday,
        },
        ...career.recentFinances.slice(0, 14),
      ],
    });
  };

  const handleSellPlayer = (player: Player) => {
    if (!career || career.squad.length <= 14) return;
    soundFx.playCash();
    const salePrice = Math.round(player.marketValue * 0.85);
    const remainingSquad = career.squad.filter((p) => p.id !== player.id);
    let nextStarters = career.starterIds.filter((id) => id !== player.id);
    let nextBench = career.benchIds.filter((id) => id !== player.id);

    if (nextStarters.length < 11 && nextBench.length > 0) {
      nextStarters = [...nextStarters, nextBench[0]];
      nextBench = nextBench.slice(1);
    }

    persistCareer({
      ...career,
      budgetEuro: career.infiniteEuro ? career.budgetEuro : career.budgetEuro + salePrice,
      squad: remainingSquad,
      starterIds: nextStarters,
      benchIds: nextBench,
      marketPool: [{ ...player, clubId: undefined }, ...career.marketPool],
      recentFinances: [
        {
          id: `sell_${player.id}_${Date.now()}`,
          label: `Sold ${player.name}`,
          amount: salePrice,
          matchday: career.currentMatchday,
        },
        ...career.recentFinances.slice(0, 14),
      ],
    });
    showToast(`Sold ${player.name} for ${formatEuro(salePrice)}`);
  };

  const handleScoutYouth = () => {
    if (!career) return;
    if (!career.infiniteEuro && career.items.scoutPasses <= 0) {
      showToast('No Youth Scout Passes remaining. Buy more in Stadium & Supplies.');
      return;
    }
    const positions = ['GK', 'DEF', 'MID', 'FWD'] as const;
    const pos = positions[Math.floor(Math.random() * positions.length)];
    const baseOvr = Math.min(92, 71 + career.academyLevel * 2 + Math.floor(Math.random() * 5));
    const names = [
      'Ardi Pratama',
      'Mateo Silva',
      'Lucas Bernard',
      'Julian Brandtner',
      'Koji Takahashi',
      'Tariq Al-Mansoor',
      'Santi Morales',
    ];
    const pickedName = names[Math.floor(Math.random() * names.length)];
    const wonderkid: Player = {
      id: `youth_${Date.now()}`,
      name: `${pickedName}`,
      nationality: career.leagueId === 'liga_nusantara' ? 'Indonesia' : 'International',
      age: 17 + Math.floor(Math.random() * 3),
      position: pos,
      ovr: baseOvr,
      pace: Math.min(99, baseOvr + 3),
      shooting: pos === 'GK' ? 40 : baseOvr,
      passing: baseOvr,
      defending: pos === 'FWD' ? 50 : baseOvr,
      stamina: 98,
      morale: 95,
      marketValue: Math.round(Math.pow(baseOvr - 58, 2.3) * 45000),
      wage: 22000,
      contractYears: 4,
      goals: 0,
      assists: 0,
      isLegend: false,
      clubId: career.clubId,
    };

    persistCareer({
      ...career,
      squad: [wonderkid, ...career.squad],
      benchIds: [wonderkid.id, ...career.benchIds],
      items: {
        ...career.items,
        scoutPasses: career.infiniteEuro ? career.items.scoutPasses : career.items.scoutPasses - 1,
      },
    });
    showToast(`Promoted Academy Wonderkid ${wonderkid.name} (${wonderkid.ovr} OVR ${wonderkid.position})!`);
  };

  const toggleSound = () => {
    const nextMuted = !muted;
    soundFx.muted = nextMuted;
    setMuted(nextMuted);
  };

  if (showClubPicker || !career) {
    return (
      <>
        <ClubSelectionView
          isOwner={isOwner}
          ownerEmail={OWNER_EMAIL}
          hasSavedCareer={Boolean(career)}
          onSelectClub={handleSelectClub}
          onResumeCareer={() => setShowClubPicker(false)}
          onOpenOwnerModal={() => setShowOwnerModal(true)}
          onLockOwner={handleLockOwner}
        />
        {showOwnerModal && (
          <OwnerVerifyModal
            onClose={() => setShowOwnerModal(false)}
            onVerified={handleOwnerVerified}
          />
        )}
      </>
    );
  }

  const seasonCompleted = career.currentMatchday > career.totalMatchdays;
  const navItems: Array<{ id: NavTab; label: string }> = [
    { id: 'dashboard', label: 'Dashboard' },
    { id: 'squad', label: 'Squad' },
    { id: 'transfers', label: 'Transfers' },
    { id: 'stadium', label: 'Stadium' },
    { id: 'competitions', label: 'League' },
    ...(isOwner ? [{ id: 'owner' as NavTab, label: 'Owner' }] : []),
  ];

  return (
    <div className="min-h-screen bg-[#0B1218] text-slate-100 flex flex-col">
      {/* Top Bar Contract: Zone 1 Brand | Zone 2 Nav Links | Zone 3 Primary Action */}
      <header className="sticky top-0 z-40 bg-[#0E161E]/95 backdrop-blur border-b border-white/10">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-8">
          {/* Zone 1: Brand Wordmark */}
          <a
            href="#top"
            onClick={(e) => {
              e.preventDefault();
              setActiveTab('dashboard');
            }}
            className="font-display text-xl sm:text-2xl font-extrabold tracking-tight text-white whitespace-nowrap shrink-0"
          >
            Zuya Football Manager
          </a>

          {/* Zone 2: Clean Single-Line Nav Links */}
          <nav className="hidden md:flex items-center gap-6">
            {navItems.map((item) => {
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setActiveTab(item.id)}
                  className={`py-1 text-sm font-medium transition-colors whitespace-nowrap shrink-0 border-b-2 ${
                    active
                      ? item.id === 'owner'
                        ? 'text-amber-400 border-amber-400'
                        : 'text-emerald-400 border-emerald-400'
                      : item.id === 'owner'
                      ? 'text-amber-300/80 border-transparent hover:text-amber-300'
                      : 'text-slate-400 border-transparent hover:text-white'
                  }`}
                >
                  {item.label}
                </button>
              );
            })}
          </nav>

          {/* Zone 3: Single Primary Action */}
          <div className="shrink-0">
            <button
              type="button"
              onClick={handleOpenLiveMatch}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-emerald-600 hover:bg-emerald-500 text-white text-xs sm:text-sm font-semibold transition-colors whitespace-nowrap shrink-0"
            >
              <Play className="w-3.5 h-3.5" />
              {seasonCompleted ? `Start Season ${career.season + 1}` : 'Play Matchday'}
            </button>
          </div>
        </div>

        {/* Mobile Nav Row */}
        <div className="md:hidden border-t border-white/6 px-4 py-2 flex items-center gap-4 overflow-x-auto">
          {navItems.map((item) => {
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setActiveTab(item.id)}
                className={`text-xs font-semibold whitespace-nowrap shrink-0 pb-1 border-b-2 ${
                  active
                    ? item.id === 'owner'
                      ? 'text-amber-400 border-amber-400'
                      : 'text-emerald-400 border-emerald-400'
                    : 'text-slate-400 border-transparent'
                }`}
              >
                {item.label}
              </button>
            );
          })}
        </div>
      </header>

      {/* Workspace Context Toolbar (Below Header) */}
      <div className="bg-[#111922] border-b border-white/6">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-2.5 flex flex-wrap items-center justify-between gap-3 text-xs">
          <div className="flex flex-wrap items-center gap-3 text-slate-300">
            <span className="font-semibold text-white">{career.clubName}</span>
            <span className="text-slate-500">·</span>
            <span className="font-mono-num">
              Season {career.season} · MD {Math.min(career.currentMatchday, career.totalMatchdays)}/{career.totalMatchdays}
            </span>
            <span className="text-slate-500">·</span>
            <span className="font-mono-num font-bold text-amber-400">
              {formatEuro(career.budgetEuro, career.infiniteEuro)}
            </span>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            {isOwner && (
              <button
                type="button"
                onClick={() => setActiveTab('owner')}
                className="inline-flex items-center gap-1.5 text-amber-400 hover:text-amber-300 font-semibold whitespace-nowrap"
              >
                <Crown className="w-3.5 h-3.5" />
                Owner Console
              </button>
            )}

            <PWAInstallButton variant="compact" />

            <button
              type="button"
              onClick={toggleSound}
              className="p-1 text-slate-400 hover:text-white transition-colors"
              aria-label={muted ? 'Unmute audio' : 'Mute audio'}
            >
              {muted ? <VolumeX className="w-4 h-4" /> : <Volume2 className="w-4 h-4" />}
            </button>

            <button
              type="button"
              onClick={() => setShowClubPicker(true)}
              className="inline-flex items-center gap-1 text-slate-300 hover:text-white whitespace-nowrap"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              Switch Club
            </button>

            {!isOwner ? (
              <button
                type="button"
                onClick={() => setShowOwnerModal(true)}
                className="inline-flex items-center gap-1.5 text-amber-400 hover:text-amber-300 font-semibold whitespace-nowrap"
              >
                <KeyRound className="w-3.5 h-3.5" />
                Owner Access
              </button>
            ) : (
              <button
                type="button"
                onClick={handleLockOwner}
                className="inline-flex items-center gap-1 text-slate-400 hover:text-white whitespace-nowrap"
              >
                <Lock className="w-3.5 h-3.5" />
                Lock Owner
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Main Content */}
      <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-6">
        {toastMsg && (
          <div className="mb-5 bg-emerald-500/15 border border-emerald-500/35 text-emerald-200 px-4 py-2.5 rounded-lg text-xs font-medium">
            {toastMsg}
          </div>
        )}

        {activeTab === 'dashboard' && (
          <DashboardView
            career={career}
            isOwner={isOwner}
            onNavigate={setActiveTab}
            onPlayMatchday={handleOpenLiveMatch}
            onQuickSimMatchday={() => handleQuickSimMatchday(false)}
            onAdvanceSeason={() => {
              const next = advanceSeason(career);
              persistCareer(next);
              showToast(`Season ${next.season} started!`);
            }}
          />
        )}

        {activeTab === 'squad' && (
          <SquadTacticsView
            career={career}
            onUpdateCareer={persistCareer}
            onSellPlayer={handleSellPlayer}
          />
        )}

        {activeTab === 'transfers' && (
          <TransfersView
            career={career}
            isOwner={isOwner}
            onSignPlayer={handleSignPlayer}
            onScoutYouth={handleScoutYouth}
          />
        )}

        {activeTab === 'stadium' && (
          <StadiumView
            career={career}
            isOwner={isOwner}
            onUpdateCareer={persistCareer}
          />
        )}

        {activeTab === 'competitions' && <CompetitionsView career={career} />}

        {activeTab === 'owner' && isOwner && (
          <OwnerConsoleView
            career={career}
            ownerEmail={OWNER_EMAIL}
            onUpdateCareer={persistCareer}
            onInstantWinMatchday={() => handleQuickSimMatchday(true)}
          />
        )}
      </main>

      {/* Clean Quiet Footer */}
      <footer className="border-t border-white/6 py-4 px-4 sm:px-6 lg:px-8 text-xs text-slate-500">
        <div className="max-w-7xl mx-auto flex flex-col sm:flex-row items-center justify-between gap-2">
          <span>Zuya Football Manager · Club Simulation</span>
          <span>
            {isOwner
              ? `Owner Account Verified (${OWNER_EMAIL})`
              : 'Careers saved locally on this device'}
          </span>
        </div>
      </footer>

      {liveFixture && (
        <LiveMatchModal
          career={career}
          fixture={liveFixture}
          isOwner={isOwner}
          onComplete={finalizeMatchday}
          onClose={() => setLiveFixture(null)}
        />
      )}

      {showOwnerModal && (
        <OwnerVerifyModal
          onClose={() => setShowOwnerModal(false)}
          onVerified={handleOwnerVerified}
        />
      )}

      <OfflineIndicator />
    </div>
  );
}

export default function App() {
  return (
    <ErrorBoundary>
      <ManagerApp />
    </ErrorBoundary>
  );
}
