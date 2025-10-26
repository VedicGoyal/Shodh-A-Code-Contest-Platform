"use client";

import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";

const highlights = [
  { label: "Active contests", value: "12+" },
  { label: "Avg API latency", value: "<200ms" },
  { label: "Dockerized judge", value: "Isolated" }
];

const featureCards = [
  {
    title: "Contest Workspace",
    body: "Live editor, submission history, and verdict polling aligned with the SRS MVP."
  },
  {
    title: "Leaderboards",
    body: "Penalty-aware standings with instant feedback for contestants."
  },
  {
    title: "Future Ready",
    body: "Architecture set for SSO, multi-language judging, and analytics phases."
  }
];

export default function HomePage() {
  const router = useRouter();
  const [contestId, setContestId] = useState("");
  const [username, setUsername] = useState("");
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const trimmedContestId = contestId.trim();
    const trimmedUsername = username.trim();

    if (!trimmedContestId || !trimmedUsername) {
      setError("Both contest ID and username are required.");
      return;
    }

    setError(null);
    router.push(
      `/contest/${encodeURIComponent(trimmedContestId)}?username=${encodeURIComponent(trimmedUsername)}`
    );
  };

  return (
    <main className="min-h-screen bg-slate-950 text-slate-100">
      <div className="mx-auto flex min-h-screen max-w-6xl flex-col justify-center gap-16 px-6 py-16 lg:flex-row lg:items-center">
        <section className="flex-1 space-y-8">
          <div className="inline-flex items-center gap-2 rounded-full border border-slate-800 bg-slate-900/60 px-4 py-1 text-sm text-sky-300">
            SHODH - A - CODE
          </div>
          <header className="space-y-6">
            <h1 className="text-4xl font-semibold tracking-tight sm:text-5xl">
              Contest platform foundation for Shodh hiring sprints.
            </h1>
            <p className="max-w-lg text-lg text-slate-300">
              Join the curated workspace, preview problems, submit code, and watch the live leaderboard
              tick with verdicts from the Dockerized judge.
            </p>
          </header>
          <dl className="grid gap-4 sm:grid-cols-3">
            {highlights.map((item) => (
              <div
                key={item.label}
                className="rounded-xl border border-slate-800 bg-slate-900/60 p-4 shadow-inner"
              >
                <dt className="text-xs uppercase tracking-wide text-slate-400">{item.label}</dt>
                <dd className="mt-2 text-2xl font-semibold text-sky-300">{item.value}</dd>
              </div>
            ))}
          </dl>
        </section>

        <section className="flex-1">
          <div className="mx-auto max-w-md rounded-2xl border border-slate-800 bg-slate-900/80 p-8 shadow-2xl shadow-sky-900/30 backdrop-blur">
            <div className="flex items-baseline justify-between">
              <h2 className="text-2xl font-semibold text-sky-300">Join a contest</h2>
              <span className="text-xs uppercase text-slate-400">MVP Access</span>
            </div>
            <p className="mt-2 text-sm text-slate-300">
              Authenticate with your handle and jump straight into the contest workspace.
            </p>
            <form className="mt-8 space-y-5" onSubmit={handleSubmit}>
              <div className="space-y-2">
                <label className="block text-xs font-semibold uppercase text-slate-400" htmlFor="contestId">
                  Contest ID
                </label>
                <input
                  id="contestId"
                  value={contestId}
                  onChange={(event) => setContestId(event.target.value)}
                  placeholder="shodha-2025-sprint"
                  className="w-full rounded-lg border border-slate-700 bg-slate-950/60 px-3 py-2 text-sm text-slate-50 outline-none transition focus:border-sky-400 focus:ring-2 focus:ring-sky-500/60"
                  autoComplete="off"
                />
              </div>
              <div className="space-y-2">
                <label className="block text-xs font-semibold uppercase text-slate-400" htmlFor="username">
                  Username
                </label>
                <input
                  id="username"
                  value={username}
                  onChange={(event) => setUsername(event.target.value)}
                  placeholder="coder123"
                  className="w-full rounded-lg border border-slate-700 bg-slate-950/60 px-3 py-2 text-sm text-slate-50 outline-none transition focus:border-sky-400 focus:ring-2 focus:ring-sky-500/60"
                  autoComplete="off"
                />
              </div>
              {error ? <p className="text-sm text-red-400">{error}</p> : null}
              <button
                type="submit"
                className="w-full rounded-lg bg-sky-500 px-4 py-2 text-sm font-semibold text-slate-950 transition hover:bg-sky-400"
              >
                Enter contest
              </button>
            </form>
            <p className="mt-6 text-center text-xs text-slate-400">
              Sample data available via <span className="font-mono text-slate-200">shodha-2025-sprint</span>.
            </p>
          </div>
        </section>
      </div>

      <section className="bg-slate-950/70 px-6 pb-16">
        <div className="mx-auto max-w-6xl rounded-3xl border border-slate-900 bg-slate-900/60 p-8 backdrop-blur">
          <div className="grid gap-6 md:grid-cols-3">
            {featureCards.map((card) => (
              <article
                key={card.title}
                className="rounded-2xl border border-slate-800 bg-slate-950/40 p-6 shadow-inner shadow-slate-950/80"
              >
                <h3 className="text-lg font-semibold text-sky-200">{card.title}</h3>
                <p className="mt-3 text-sm text-slate-300">{card.body}</p>
              </article>
            ))}
          </div>
        </div>
      </section>
    </main>
  );
}
