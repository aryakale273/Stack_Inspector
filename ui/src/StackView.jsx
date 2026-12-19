function Badge({ className, children }) {
  return (
    <span className={`rounded px-1.5 py-0.5 text-xs font-bold tracking-wide ${className}`}>{children}</span>
  );
}

/** Draws the stack with the top element first. `items` is bottom first, as the API sends it. */
export default function StackView({ items, min }) {
  const topIndex = items.length - 1;

  return (
    <div className="rounded-b-xl border-x-4 border-b-4 border-slate-400 px-3 pt-6 pb-3">
      {items.length === 0 ? (
        <p className="py-10 text-center text-slate-500">The stack is empty. Push a value to start.</p>
      ) : (
        <ol aria-label="Stack, top first" className="flex max-h-[28rem] flex-col gap-1.5 overflow-y-auto">
          {items
            .map((value, index) => {
              const isTop = index === topIndex;
              const isMin = value === min;
              return (
                <li
                  key={index}
                  className={`flex shrink-0 items-center justify-between gap-3 rounded-md border px-3 py-2 ${
                    isMin ? 'border-amber-400 bg-amber-100' : 'border-indigo-200 bg-indigo-50'
                  } ${isTop ? 'border-2 border-indigo-600' : ''}`}
                >
                  <span className="font-mono break-all">{value}</span>
                  <span className="flex shrink-0 gap-1">
                    {isMin && <Badge className="bg-amber-300 text-amber-950">MIN</Badge>}
                    {isTop && <Badge className="bg-indigo-600 text-white">TOP</Badge>}
                  </span>
                </li>
              );
            })
            .reverse()}
        </ol>
      )}
    </div>
  );
}
