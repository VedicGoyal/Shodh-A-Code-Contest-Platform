"use client";

import dynamic from "next/dynamic";
import useSWR from "swr";
import { useEffect, useMemo, useState, useCallback } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { java } from "@codemirror/lang-java";
import { oneDark } from "@codemirror/theme-one-dark";

const CodeEditor = dynamic(() => import("@uiw/react-codemirror"), { ssr: false });

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

type Problem = {
  id: string;
  title: string;
  statement: string;
  timeLimitMs: number;
  memoryLimitMb: number;
  ordinal: number;
};

type ContestResponse = {
  id: string;
  title: string;
  description?: string;
  startTime?: string;
  endTime?: string;
  problems: Problem[];
};

type SubmissionStatus = "PENDING" | "QUEUED" | "RUNNING" | "COMPLETED" | "FAILED";

type SubmissionVerdict =
  | "UNKNOWN"
  | "ACCEPTED"
  | "WRONG_ANSWER"
  | "RUNTIME_ERROR"
  | "TIME_LIMIT_EXCEEDED"
  | "MEMORY_LIMIT_EXCEEDED"
  | "COMPILATION_ERROR";

type SubmissionResponse = {
  submissionId: string;
  status: SubmissionStatus;
  verdict: SubmissionVerdict;
  createdAt: string;
};

type SubmissionDetailResponse = SubmissionResponse & {
  contestId: string;
  problemId: string;
  username: string;
  language: string;
  updatedAt?: string;
  judgeStartedAt?: string;
  judgeCompletedAt?: string;
  executionTimeMs?: number;
  memoryKb?: number;
  stdout?: string;
  stderr?: string;
};

type LeaderboardEntryResponse = {
  username: string;
  solved: number;
  penalty: number;
  solvedProblems: string[];
  attemptsPerProblem: Record<string, number>;
};

type LeaderboardResponse = {
  entries: LeaderboardEntryResponse[];
  generatedAt: string;
};

interface LocalSubmission {
  id: string;
  problemId: string;
  status: SubmissionStatus;
  verdict: SubmissionVerdict;
  createdAt: string;
  updatedAt?: string;
  judgeCompletedAt?: string;
  executionTimeMs?: number;
  memoryKb?: number;
  stdout?: string;
  stderr?: string;
}

const fetcher = async <T,>(path: string): Promise<T> => {
  const response = await fetch(`${API_BASE_URL}${path}`, { cache: "no-store" });
  if (!response.ok) {
    throw new Error(`Request failed with status ${response.status}`);
  }
  return response.json();
};

const terminalStatuses: SubmissionStatus[] = ["COMPLETED", "FAILED"];

const AVAILABLE_LANGUAGES = [
  { id: "java", label: "Java 21", enabled: true },
  { id: "python", label: "Python 3.11", enabled: false },
  { id: "cpp", label: "C++17", enabled: false }
];

const JAVA_TEMPLATE = `import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        // TODO: implement solution
    }
}
`;

const LANGUAGE_TEMPLATES: Record<string, string> = {
  java: JAVA_TEMPLATE,
  python: `def solve():
    # TODO: implement solution
    pass


if __name__ == "__main__":
    solve()
`,
  cpp: `#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    // TODO: implement solution
    return 0;
}
`
};

const verdictClasses: Record<SubmissionVerdict, string> = {
  UNKNOWN: "bg-slate-700/50 text-slate-200",
  ACCEPTED: "bg-emerald-500/20 text-emerald-300 border border-emerald-400/30",
  WRONG_ANSWER: "bg-rose-500/20 text-rose-300 border border-rose-400/30",
  RUNTIME_ERROR: "bg-rose-500/20 text-rose-300 border border-rose-400/30",
  TIME_LIMIT_EXCEEDED: "bg-amber-500/20 text-amber-200 border border-amber-400/30",
  MEMORY_LIMIT_EXCEEDED: "bg-amber-500/20 text-amber-200 border border-amber-400/30",
  COMPILATION_ERROR: "bg-sky-500/20 text-sky-200 border border-sky-400/30"
};

const formatTime = (value?: string) => (value ? new Date(value).toLocaleTimeString() : "-");

const formatDuration = (ms?: number) => {
  if (ms == null) {
    return "-";
  }
  if (ms < 1000) {
    return `${ms} ms`;
  }
  const seconds = (ms / 1000).toFixed(2);
  return `${seconds} s`;
};

const verdictText = (verdict: SubmissionVerdict) => verdict.replaceAll("_", " ");

export default function ContestPage({ params }: { params: { contestId: string } }) {
  const router = useRouter();
  const searchParams = useSearchParams();
  const contestId = params.contestId;
  const username = searchParams.get("username")?.trim() ?? "";

  const [codeByProblem, setCodeByProblem] = useState<Record<string, string>>({});
  const [selectedLanguage, setSelectedLanguage] = useState("java");
  const [selectedProblemId, setSelectedProblemId] = useState<string | null>(null);
  const [submissions, setSubmissions] = useState<LocalSubmission[]>([]);
  const [submissionError, setSubmissionError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    if (!username) {
      router.replace("/");
    }
  }, [username, router]);

  const {
    data: contest,
    error: contestError,
    isLoading: contestLoading
  } = useSWR<ContestResponse>(
    username ? `/api/contests/${encodeURIComponent(contestId)}` : null,
    fetcher
  );

  const { data: leaderboard } = useSWR<LeaderboardResponse>(
    username ? `/api/contests/${encodeURIComponent(contestId)}/leaderboard` : null,
    fetcher,
    { refreshInterval: 15000 }
  );

  useEffect(() => {
    if (contest && contest.problems.length > 0) {
      setSelectedProblemId((current) => current ?? contest.problems[0].id);
    }
  }, [contest]);

  useEffect(() => {
    if (!selectedProblemId) {
      return;
    }
    setCodeByProblem((current) => {
      const existing = current[selectedProblemId];
      if (existing !== undefined && existing.trim().length > 0) {
        return current;
      }
      return {
        ...current,
        [selectedProblemId]: LANGUAGE_TEMPLATES[selectedLanguage] ?? ""
      };
    });
  }, [selectedLanguage, selectedProblemId]);

  const selectedProblem = useMemo(
    () => contest?.problems.find((problem) => problem.id === selectedProblemId) ?? null,
    [contest, selectedProblemId]
  );

  const editorExtensions = useMemo(() => {
    if (selectedLanguage === "java") {
      return [java()];
    }
    return [];
  }, [selectedLanguage]);

  const selectedLanguageMeta = useMemo(
    () => AVAILABLE_LANGUAGES.find((language) => language.id === selectedLanguage),
    [selectedLanguage]
  );

  useEffect(() => {
    const pending = submissions.filter((submission) => !terminalStatuses.includes(submission.status));
    if (pending.length === 0) {
      return;
    }

    const interval = window.setInterval(async () => {
      const updates = await Promise.all(
        pending.map(async (localSubmission) => {
          try {
            return await fetcher<SubmissionDetailResponse>(
              `/api/submissions/${encodeURIComponent(localSubmission.id)}`
            );
          } catch (error) {
            console.error("Failed to poll submission", error);
            return null;
          }
        })
      );

      setSubmissions((current) =>
        current.map((item) => {
          const update = updates.find((detail) => detail?.submissionId === item.id);
          if (!update) {
            return item;
          }
          return {
            id: update.submissionId,
            problemId: update.problemId,
            status: update.status,
            verdict: update.verdict,
            createdAt: update.createdAt,
            updatedAt: update.updatedAt,
            judgeCompletedAt: update.judgeCompletedAt,
            executionTimeMs: update.executionTimeMs,
            memoryKb: update.memoryKb,
            stdout: update.stdout,
            stderr: update.stderr
          };
        })
      );
    }, 3000);

    return () => window.clearInterval(interval);
  }, [submissions]);

  const handleCodeChange = useCallback((problemId: string, value: string) => {
    setCodeByProblem((current) => ({
      ...current,
      [problemId]: value
    }));
  }, []);

  const handleSubmit = useCallback(async () => {
    if (!selectedProblem) {
      setSubmissionError("Select a problem before submitting code.");
      return;
    }

    const sourceCode = codeByProblem[selectedProblem.id]?.trim();
    if (!sourceCode) {
      setSubmissionError("Enter code before submitting.");
      return;
    }

    setSubmissionError(null);
    setIsSubmitting(true);

    try {
      const response = await fetch(`${API_BASE_URL}/api/submissions`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          contestId,
          problemId: selectedProblem.id,
          username,
          language: selectedLanguage,
          sourceCode
        })
      });

      if (!response.ok) {
        const message = await response.text();
        throw new Error(message || `Submission failed with status ${response.status}`);
      }

      const payload = (await response.json()) as SubmissionResponse;
      setSubmissions((current) => [
        {
          id: payload.submissionId,
          problemId: selectedProblem.id,
          status: payload.status,
          verdict: payload.verdict,
          createdAt: payload.createdAt
        },
        ...current
      ]);
    } catch (error) {
      console.error(error);
      setSubmissionError(error instanceof Error ? error.message : "Submission failed.");
    } finally {
      setIsSubmitting(false);
    }
  }, [codeByProblem, contestId, selectedLanguage, selectedProblem, username]);

  if (!username) {
    return null;
  }

  if (contestError) {
    return (
      <main className="flex min-h-screen items-center justify-center bg-slate-950 p-4 text-red-300">
        <div className="max-w-lg text-center">
          <h1 className="text-2xl font-semibold">Unable to load contest</h1>
          <p className="mt-4 text-sm text-red-200">{String(contestError)}</p>
          <button
            className="mt-6 rounded-md bg-sky-500 px-4 py-2 text-slate-900"
            onClick={() => router.replace("/")}
          >
            Go back
          </button>
        </div>
      </main>
    );
  }

  if (contestLoading || !contest) {
    return (
      <main className="flex min-h-screen items-center justify-center bg-slate-950 p-4 text-slate-300">
        <p>Loading contest...</p>
      </main>
    );
  }

  return (
    <main className="flex min-h-screen flex-col bg-slate-950 text-slate-100">
      <header className="border-b border-slate-800 bg-slate-900/80 px-6 py-4">
        <div className="mx-auto flex max-w-6xl flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h1 className="text-2xl font-semibold text-sky-300">{contest.title}</h1>
            <p className="text-sm text-slate-300">
              Logged in as <span className="font-medium text-slate-100">{username}</span>
            </p>
          </div>
          <button
            className="rounded-md border border-slate-600 px-3 py-1 text-sm transition hover:border-sky-400 hover:text-sky-300"
            onClick={() => router.replace("/")}
          >
            Leave contest
          </button>
        </div>
      </header>

      <div className="mx-auto flex w-full max-w-6xl flex-1 flex-col gap-4 p-4 lg:flex-row">
        <aside className="w-full rounded-lg border border-slate-800 bg-slate-900/60 p-4 lg:w-64">
          <h2 className="text-lg font-semibold text-slate-100">Problems</h2>
          <ul className="mt-3 space-y-2">
            {contest.problems.map((problem) => (
              <li key={problem.id}>
                <button
                  onClick={() => setSelectedProblemId(problem.id)}
                  className={`w-full rounded-md px-3 py-2 text-left text-sm transition ${
                    selectedProblemId === problem.id
                      ? "bg-sky-500/20 text-sky-300"
                      : "hover:bg-slate-800"
                  }`}
                >
                  <span className="mr-2 text-xs text-slate-400">{problem.ordinal}.</span>
                  {problem.title}
                </button>
              </li>
            ))}
          </ul>
          <div className="mt-6 text-xs text-slate-400">
            <p>
              Time / memory limits follow backend configuration. Review the contestant guide for
              detailed rules.
            </p>
          </div>
        </aside>

        <section className="flex w-full flex-1 flex-col gap-4">
          <article className="flex-1 rounded-lg border border-slate-800 bg-slate-900/60 p-4">
            {selectedProblem ? (
              <>
                <header className="mb-4 border-b border-slate-800 pb-3">
                  <h2 className="text-xl font-semibold text-slate-50">{selectedProblem.title}</h2>
                  <p className="mt-1 text-sm text-slate-300">
                    Time limit: {selectedProblem.timeLimitMs} ms - Memory limit: {selectedProblem.memoryLimitMb} MB
                  </p>
                </header>
                <pre className="whitespace-pre-wrap rounded-md bg-slate-950/70 p-4 text-sm text-slate-200">
                  {selectedProblem.statement}
                </pre>
              </>
            ) : (
              <p className="text-sm text-slate-400">Select a problem to view the statement.</p>
            )}
          </article>

          <article className="rounded-lg border border-slate-800 bg-slate-900/60 p-4">
            <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
              <h3 className="text-lg font-semibold text-slate-100">Solution Editor</h3>
              <label className="flex items-center gap-3 text-xs uppercase tracking-wide text-slate-400">
                Language
                <select
                  value={selectedLanguage}
                  onChange={(event) => setSelectedLanguage(event.target.value)}
                  className="rounded-md border border-slate-700 bg-slate-950 px-2 py-1 text-[11px] text-slate-100 focus:border-sky-400 focus:outline-none"
                >
                  {AVAILABLE_LANGUAGES.map((language) => (
                    <option key={language.id} value={language.id} disabled={!language.enabled}>
                      {language.label}
                      {language.enabled ? "" : " (coming soon)"}
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <div className="mt-3 overflow-hidden rounded-md border border-slate-700">
              <CodeEditor
                value={selectedProblem ? codeByProblem[selectedProblem.id] ?? "" : ""}
                height="260px"
                theme={oneDark}
                extensions={editorExtensions}
                basicSetup={{
                  lineNumbers: true,
                  highlightActiveLine: true,
                  highlightActiveLineGutter: true,
                  bracketMatching: true
                }}
                onChange={(value) =>
                  selectedProblem && handleCodeChange(selectedProblem.id, value)
                }
              />
            </div>
            {selectedLanguageMeta && !selectedLanguageMeta.enabled ? (
              <p className="mt-2 text-xs text-amber-300">
                {selectedLanguageMeta.label} support lands with the multi-language judging rollout.
              </p>
            ) : (
              <p className="mt-2 text-xs text-slate-400">
                Currently executing submissions in {selectedLanguageMeta?.label ?? "Java"} sandbox.
              </p>
            )}
            {submissionError ? <p className="mt-2 text-sm text-red-400">{submissionError}</p> : null}
            <button
              className="mt-4 rounded-md bg-sky-500 px-4 py-2 text-sm font-semibold text-slate-900 transition hover:bg-sky-400 disabled:cursor-not-allowed disabled:bg-slate-700 disabled:text-slate-400"
              onClick={handleSubmit}
              disabled={!selectedProblem || isSubmitting}
            >
              {isSubmitting ? "Submitting..." : "Submit Solution"}
            </button>
          </article>
        </section>

        <aside className="w-full space-y-4 lg:w-80">
          <section className="rounded-lg border border-slate-800 bg-slate-900/60 p-4">
            <header className="flex items-center justify-between border-b border-slate-800 pb-2">
              <h3 className="text-lg font-semibold text-slate-100">Leaderboard</h3>
              <span className="text-xs text-slate-400">
                Updated {leaderboard ? formatTime(leaderboard.generatedAt) : "..."}
              </span>
            </header>
            <ol className="mt-3 space-y-2 text-sm">
              {leaderboard?.entries.length ? (
                leaderboard.entries.map((entry, index) => {
                  const solvedSet = new Set(entry.solvedProblems);
                  return (
                    <li
                      key={entry.username}
                      className="rounded-md border border-slate-800 bg-slate-950/40 p-3"
                    >
                      <div className="flex items-center justify-between gap-3">
                        <div>
                          <span className="font-semibold text-slate-100">
                            {index + 1}. {entry.username}
                          </span>
                          <div className="mt-1 text-xs text-slate-300">
                            Solved {entry.solved} - Penalty {entry.penalty}
                          </div>
                        </div>
                        <div className="flex flex-wrap gap-1 text-[11px] text-slate-300">
                          {contest.problems.map((problem) => {
                            const attempts = entry.attemptsPerProblem[problem.id] ?? 0;
                            const solved = solvedSet.has(problem.id);
                            return (
                              <span
                                key={`${entry.username}-${problem.id}`}
                                className={`rounded-full px-2 py-1 ${
                                  solved ? "bg-emerald-500/20 text-emerald-200" : "bg-slate-800 text-slate-300"
                                }`}
                              >
                                {problem.ordinal}:{" "}
                                {solved ? "OK" : attempts > 0 ? attempts : "-"}
                              </span>
                            );
                          })}
                        </div>
                      </div>
                    </li>
                  );
                })
              ) : (
                <li className="text-sm text-slate-400">No standings yet.</li>
              )}
            </ol>
          </section>

          <section className="rounded-lg border border-slate-800 bg-slate-900/60 p-4">
            <header className="border-b border-slate-800 pb-2">
              <h3 className="text-lg font-semibold text-slate-100">Recent Submissions</h3>
            </header>
            <ul className="mt-3 space-y-2 text-xs">
              {submissions.length === 0 ? (
                <li className="text-slate-400">No submissions yet.</li>
              ) : (
                submissions.slice(0, 10).map((submission) => (
                  <li
                    key={submission.id}
                    className="rounded-md border border-slate-800 bg-slate-950/40 p-3"
                  >
                    <div className="flex items-center justify-between gap-3">
                      <div>
                        <div className="font-semibold text-slate-200">{submission.problemId}</div>
                        <div className="mt-1 text-slate-400">
                          {terminalStatuses.includes(submission.status)
                            ? formatDuration(submission.executionTimeMs)
                            : "Processing..."}
                          {" "}
                          {submission.judgeCompletedAt || submission.updatedAt
                            ? `at ${formatTime(submission.judgeCompletedAt ?? submission.updatedAt)}`
                            : ""}
                        </div>
                      </div>
                      <span className={`rounded-full px-2 py-1 text-[11px] font-semibold ${verdictClasses[submission.verdict]}`}>
                        {verdictText(submission.verdict)}
                      </span>
                    </div>
                    {submission.stdout ? (
                      <details className="mt-2">
                        <summary className="cursor-pointer text-slate-300">Stdout</summary>
                        <pre className="mt-1 max-h-32 overflow-auto rounded bg-slate-950/80 p-2 text-[11px] text-slate-200">
                          {submission.stdout}
                        </pre>
                      </details>
                    ) : null}
                    {submission.stderr ? (
                      <details className="mt-2">
                        <summary className="cursor-pointer text-slate-300">Stderr</summary>
                        <pre className="mt-1 max-h-32 overflow-auto rounded bg-slate-950/80 p-2 text-[11px] text-rose-200">
                          {submission.stderr}
                        </pre>
                      </details>
                    ) : null}
                  </li>
                ))
              )}
            </ul>
          </section>
        </aside>
      </div>
    </main>
  );
}

