/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        surface: {
          base: 'var(--color-surface-base)',
          card: 'var(--color-surface-card)',
          raised: 'var(--color-surface-raised)',
          inset: 'var(--color-surface-inset)',
          hover: 'var(--color-surface-hover)',
        },
        ink: {
          deep: '#07080d',
          page: '#0b0d14',
          card: '#11141c',
          raised: '#1a1e28',
          text: '#eef0f5',
          secondary: '#a3a9b8',
          muted: '#7a8296',
        },
        slate: {
          50: '#f7f8fa',
          100: '#eef0f5', // Primary text
          200: '#cbd0dc',
          300: '#a3a9b8', // Secondary text
          400: '#7a8296', // Muted text
          500: '#7a8296', // Remapped so text-slate-500 passes WCAG AA contrast
          600: '#4d5465',
          700: '#232936',
          800: '#1a1e28', // Raised surface / hairline border
          900: '#11141c', // Card surface
          950: '#0b0d14', // Page surface
        },
        'amber-text': 'var(--color-amber-text)',
        'amber-primary': 'var(--color-amber-primary)',
        'amber-surface': 'var(--color-amber-surface)',
        'amber-border': 'var(--color-amber-border)',
      },
      transitionTimingFunction: {
        DEFAULT: 'cubic-bezier(0.22, 1, 0.36, 1)',
        unslop: 'cubic-bezier(0.22, 1, 0.36, 1)',
      },
      borderRadius: {
        card: 'var(--radius-card)',
        control: 'var(--radius-control)',
      },
      keyframes: {
        popup: {
          '0%': { opacity: '0', transform: 'scale(0.92) translateY(8px)' },
          '65%': { opacity: '1', transform: 'scale(1.02) translateY(-2px)' },
          '100%': { opacity: '1', transform: 'scale(1) translateY(0)' },
        },
        popout: {
          '0%': { opacity: '1', transform: 'scale(1)' },
          '100%': { opacity: '0', transform: 'scale(0.92)' },
        },
        slideUp: {
          '0%': { opacity: '0', transform: 'translateY(16px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
        slideDown: {
          '0%': { opacity: '0', transform: 'translateY(-16px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
        slideLeft: {
          '0%': { opacity: '0', transform: 'translateX(24px)' },
          '100%': { opacity: '1', transform: 'translateX(0)' },
        },
        slideRight: {
          '0%': { opacity: '0', transform: 'translateX(-24px)' },
          '100%': { opacity: '1', transform: 'translateX(0)' },
        },
        drawerUp: {
          '0%': { transform: 'translateY(100%)', opacity: '0.6' },
          '100%': { transform: 'translateY(0)', opacity: '1' },
        },
        pulseGlow: {
          '0%, 100%': { boxShadow: '0 0 15px rgba(6, 182, 212, 0.25)' },
          '50%': { boxShadow: '0 0 30px rgba(6, 182, 212, 0.65)' },
        },
        shimmer: {
          '0%': { backgroundPosition: '-200% 0' },
          '100%': { backgroundPosition: '200% 0' },
        },
        bounceSubtle: {
          '0%, 100%': { transform: 'translateY(0)' },
          '50%': { transform: 'translateY(-4px)' },
        },
      },
      animation: {
        popup: 'popup 0.28s cubic-bezier(0.16, 1, 0.3, 1) forwards',
        popout: 'popout 0.2s cubic-bezier(0.16, 1, 0.3, 1) forwards',
        'slide-up': 'slideUp 0.25s cubic-bezier(0.16, 1, 0.3, 1) forwards',
        'slide-down': 'slideDown 0.25s cubic-bezier(0.16, 1, 0.3, 1) forwards',
        'slide-left': 'slideLeft 0.25s cubic-bezier(0.16, 1, 0.3, 1) forwards',
        'slide-right': 'slideRight 0.25s cubic-bezier(0.16, 1, 0.3, 1) forwards',
        'drawer-up': 'drawerUp 0.3s cubic-bezier(0.16, 1, 0.3, 1) forwards',
        'pulse-glow': 'pulseGlow 2.5s infinite ease-in-out',
        shimmer: 'shimmer 2.5s infinite linear',
        'bounce-subtle': 'bounceSubtle 2s infinite ease-in-out',
      },
    },
  },
  plugins: [],
}
