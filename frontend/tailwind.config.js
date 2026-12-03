/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        navy: {
          700: '#1f3b63',
          800: '#152b4a',
          900: '#0b1d36',
        },
      },
    },
  },
  plugins: [],
}
