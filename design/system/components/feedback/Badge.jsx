import React from 'react';

/**
 * C-BADGE. A count on a home button: a solid danger circle with the number in cream, ringed in the background so it
 * stays apart from the mark. 30 high so it reads at a glance; 9+ above nine. Never a bare dot: a dot says nothing to
 * someone who does not know the convention. The button around it says the same in words for TalkBack.
 */
export function Badge({ count, style }) {
  if (!count || count < 1) return null;
  return (
    <span aria-hidden="true"
      style={{ minWidth: 30, height: 30, padding: '0 8px', boxSizing: 'border-box', borderRadius: 15, background: 'var(--nn-fill-danger)', color: 'var(--nn-on-danger)', boxShadow: '0 0 0 3px var(--nn-bg)', display: 'inline-flex', alignItems: 'center', justifyContent: 'center', fontFamily: 'var(--nn-font)', fontWeight: 700, fontSize: 18, lineHeight: 1, fontVariantNumeric: 'tabular-nums', flex: 'none', ...style }}>
      {count > 9 ? '9+' : count}
    </span>
  );
}
