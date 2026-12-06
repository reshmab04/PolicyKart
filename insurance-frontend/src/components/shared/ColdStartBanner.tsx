import { useState, useEffect } from 'react';
import { Loader2, Server } from 'lucide-react';

export function ColdStartBanner() {
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const handler = () => setVisible(true);
    window.addEventListener('api:cold-start', handler);

    const hideOnSuccess = () => {
      const originalFetch = window.fetch;
      window.fetch = async (...args) => {
        const result = await originalFetch(...args);
        if (result.ok) setVisible(false);
        return result;
      };
    };

    const timer = setInterval(() => {
      if (visible) {
        fetch('/api/health', { method: 'GET' })
          .then((res) => { if (res.ok) setVisible(false); })
          .catch(() => {});
      }
    }, 5000);

    hideOnSuccess();
    return () => {
      window.removeEventListener('api:cold-start', handler);
      clearInterval(timer);
    };
  }, [visible]);

  if (!visible) return null;

  return (
    <div className="fixed inset-x-0 top-0 z-[100] flex items-center justify-center gap-3 bg-amber-500 px-4 py-2.5 text-sm font-medium text-white shadow-lg">
      <Server className="h-4 w-4 shrink-0" />
      <span>Server is waking up (free tier cold start). This may take 1–2 minutes.</span>
      <Loader2 className="h-4 w-4 animate-spin shrink-0" />
      <button
        onClick={() => setVisible(false)}
        className="ml-2 rounded px-2 py-0.5 text-xs hover:bg-amber-600"
      >
        Dismiss
      </button>
    </div>
  );
}
