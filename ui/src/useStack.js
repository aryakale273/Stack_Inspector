import { useCallback, useEffect, useRef, useState } from 'react';
import * as api from './api.js';

/**
 * Mirrors the server's stack. The state shown always comes from a server response,
 * never from a local guess at what an operation did.
 *
 * status: 'loading' until the first reply, 'ready' when in sync, 'offline' when the
 * server cannot be read and the last known stack may be out of date.
 */
export function useStack() {
  const [stack, setStack] = useState(null);
  const [status, setStatus] = useState('loading');
  const [busy, setBusy] = useState(false);
  // Refs, because two clicks can arrive before React re-renders with busy = true.
  const busyRef = useRef(false);
  const latestRequest = useRef(0);

  /** Reads the server's state, ignoring the reply if a newer request has started since. */
  const refresh = useCallback(async () => {
    const id = ++latestRequest.current;
    try {
      const state = await api.getState();
      if (id === latestRequest.current) {
        setStack(state);
        setStatus('ready');
      }
    } catch {
      if (id === latestRequest.current) {
        setStatus('offline');
      }
    }
  }, []);

  /**
   * Runs one operation at a time. `operation` resolves to the new stack state.
   * If it fails, the real state is read back before the error is rethrown.
   * Returns false if another operation was still running and nothing was sent.
   */
  const run = useCallback(
    async (operation) => {
      if (busyRef.current) {
        return false;
      }
      busyRef.current = true;
      setBusy(true);
      latestRequest.current++;
      try {
        setStack(await operation());
        setStatus('ready');
        return true;
      } catch (error) {
        await refresh();
        throw error;
      } finally {
        busyRef.current = false;
        setBusy(false);
      }
    },
    [refresh],
  );

  useEffect(() => {
    // Another tab or client may have changed the stack while this one was in the background.
    const onFocus = () => {
      if (!busyRef.current) {
        refresh();
      }
    };
    refresh();
    window.addEventListener('focus', onFocus);
    return () => window.removeEventListener('focus', onFocus);
  }, [refresh]);

  return { stack, status, busy, run, refresh };
}
