import { useRef, useState } from 'react';
import * as api from './api.js';
import StackView from './StackView.jsx';
import { useStack } from './useStack.js';
import { validateValue } from './validation.js';

const BUTTON =
  'rounded-lg px-4 py-2 font-semibold focus-visible:outline-2 focus-visible:outline-offset-2 ' +
  'focus-visible:outline-indigo-600 disabled:cursor-not-allowed disabled:opacity-40';
const SECONDARY = `${BUTTON} border border-slate-300 bg-white enabled:hover:bg-slate-100`;

function Stat({ label, value }) {
  return (
    <div className="min-w-0 rounded-lg bg-slate-100 px-3 py-2">
      <dt className="text-xs font-medium text-slate-600">{label}</dt>
      <dd className="font-mono font-semibold break-all">{value ?? '–'}</dd>
    </div>
  );
}

export default function App() {
  const { stack, status, busy, run, refresh } = useStack();
  const [input, setInput] = useState('');
  const [inputError, setInputError] = useState(null);
  const [notice, setNotice] = useState(null); // { kind: 'success' | 'error', text }
  const inputRef = useRef(null);

  const ready = status === 'ready';
  const canRemove = ready && stack.size > 0;

  /** Runs an operation and reports the outcome. `describe` builds the success text. */
  async function perform(operation, describe) {
    try {
      if (!(await run(operation))) {
        return false;
      }
      setNotice({ kind: 'success', text: describe() });
      return true;
    } catch (error) {
      setNotice({ kind: 'error', text: error.message });
      return false;
    }
  }

  async function handlePush(event) {
    event.preventDefault();
    inputRef.current.focus();
    const value = input.trim();
    const problem = validateValue(value);
    setInputError(problem);
    if (problem) {
      setNotice(null);
      return;
    }
    if (!ready) {
      return;
    }
    if (await perform(() => api.push(value), () => `Pushed ${value}`)) {
      // Keep anything the user typed while the request was running.
      setInput((current) => (current === input ? '' : current));
    }
  }

  function handlePop() {
    let popped;
    perform(
      async () => {
        const result = await api.pop();
        popped = result.popped;
        return result.state;
      },
      () => `Popped ${popped}`,
    );
  }

  function handleClear() {
    perform(api.clear, () => 'Stack cleared');
  }

  function handleRetry() {
    setNotice(null);
    refresh();
  }

  return (
    <main className="min-h-screen bg-slate-50 px-4 py-10 font-sans text-slate-900">
      <div className="mx-auto max-w-lg rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
        <h1 className="mb-5 text-2xl font-bold">Stack Inspector</h1>

        <form onSubmit={handlePush} noValidate>
          <label htmlFor="value" className="mb-1 block text-sm font-medium">
            Value to push
          </label>
          <div className="flex gap-2">
            <input
              id="value"
              ref={inputRef}
              autoFocus
              autoComplete="off"
              className={`min-w-0 flex-1 rounded-lg border px-3 py-2 font-mono focus:outline-2 ${
                inputError ? 'border-red-500 focus:outline-red-500' : 'border-slate-300 focus:outline-indigo-600'
              }`}
              value={input}
              onChange={(e) => {
                setInput(e.target.value);
                setInputError(null);
              }}
              placeholder="e.g. 42 or -7"
              aria-invalid={inputError !== null}
              aria-describedby="value-error"
            />
            <button
              type="submit"
              className={`${BUTTON} bg-indigo-600 text-white enabled:hover:bg-indigo-700`}
              disabled={!ready}
              aria-disabled={busy}
            >
              Push
            </button>
          </div>
          <p id="value-error" role="alert" className="mt-1 min-h-5 text-sm break-words text-red-700">
            {inputError}
          </p>
        </form>

        <div className="mt-2 flex gap-2">
          <button type="button" className={SECONDARY} onClick={handlePop} disabled={!canRemove} aria-disabled={busy}>
            Pop
          </button>
          <button type="button" className={SECONDARY} onClick={handleClear} disabled={!canRemove} aria-disabled={busy}>
            Clear
          </button>
        </div>

        <p
          role="status"
          className={`mt-4 min-h-6 break-all ${notice?.kind === 'error' ? 'text-red-700' : 'text-green-700'}`}
        >
          {busy ? <span className="text-slate-500">Working…</span> : status !== 'offline' && notice?.text}
        </p>

        {status === 'offline' && (
          <div role="alert" className="mt-3 flex items-center gap-3 rounded-lg bg-red-50 p-3 text-sm text-red-800">
            <span className="flex-1">
              Can’t reach the server.{stack && ' The stack below may be out of date.'}
            </span>
            <button type="button" className={SECONDARY} onClick={handleRetry}>
              Retry
            </button>
          </div>
        )}

        {status === 'loading' && <p className="mt-6 text-slate-500">Loading the stack…</p>}

        {stack && (
          <section className={`mt-4 ${ready ? '' : 'opacity-50'}`}>
            <dl className="mb-4 grid grid-cols-[1fr_2fr] gap-2">
              <Stat label="Size" value={stack.size} />
              <Stat label="Minimum" value={stack.min} />
            </dl>
            <StackView items={stack.items} min={stack.min} />
          </section>
        )}
      </div>
    </main>
  );
}
