/** @type {import('tailwindcss').Config} */
export default {
  darkMode: ['selector', '[data-theme="dark"]'],
  content: ['./index.html', './src/**/*.{js,jsx,ts,tsx}'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['"Inter"', '"Source Sans 3"', 'sans-serif'],
        display: ['"Space Grotesk"', 'sans-serif']
      },
      colors: {
        workspace: {
          bg: '#0B1121',
          card: '#151C2C',
          border: '#1F2937', // or #2A3441
          muted: '#1E293B',
          text: '#F8FAFC',
          textMuted: '#94A3B8'
        },
        accent: {
          DEFAULT: '#F97316',
          orange: '#F97316',
          green: '#10B981',
          blue: '#3B82F6',
          purple: '#8B5CF6'
        }
      },
      boxShadow: {
        panel: '0 20px 48px rgba(0, 0, 0, 0.25)',
        glow: '0 0 15px rgba(249, 115, 22, 0.4)'
      },
      borderRadius: {
        panel: '24px'
      }
    }
  },
  plugins: []
};
