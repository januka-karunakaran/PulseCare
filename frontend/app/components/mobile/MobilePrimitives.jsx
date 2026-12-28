"use client";

export function MobileContainer({ children, className = "" }) {
  return (
    <div className={`patient-mobile-container mobile-safe-bottom space-y-4 px-3 sm:px-4 md:px-6 ${className}`}>
      {children}
    </div>
  );
}

export function MobileCard({ children, className = "", onClick }) {
  return (
    <div
      onClick={onClick}
      className={`card p-4 rounded-xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 ${
        onClick ? "cursor-pointer active:scale-[0.99] transition" : ""
      } ${className}`}
    >
      {children}
    </div>
  );
}

export function MobileActionButton({ children, variant = "primary", className = "", ...props }) {
  const styles =
    variant === "secondary"
      ? "btn btn-secondary"
      : variant === "danger"
      ? "btn btn-danger"
      : "btn btn-primary";
  return (
    <button
      {...props}
      className={`${styles} mobile-touch-target inline-flex items-center justify-center gap-2 px-4 py-2.5 text-sm font-semibold rounded-xl ${className}`}
    >
      {children}
    </button>
  );
}

export function MobileEmptyState({ icon, title, description, action }) {
  return (
    <div className="card p-6 text-center space-y-2 rounded-xl border border-dashed border-slate-300 dark:border-slate-700">
      {icon && <div className="text-2xl text-slate-400 flex justify-center">{icon}</div>}
      <div className="font-semibold text-sm text-slate-800 dark:text-slate-100">{title}</div>
      {description && <p className="text-xs text-slate-500 max-w-sm mx-auto">{description}</p>}
      {action && <div className="pt-2 flex justify-center">{action}</div>}
    </div>
  );
}

export function MobileSkeleton({ rows = 3 }) {
  return (
    <div className="space-y-3" aria-busy="true" aria-label="Loading">
      {Array.from({ length: rows }).map((_, i) => (
        <div key={i} className="h-20 rounded-xl bg-slate-200/70 dark:bg-slate-800 animate-pulse" />
      ))}
    </div>
  );
}
