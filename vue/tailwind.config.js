/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: '#154212',
        secondary: '#7d562d',
        'secondary-container': '#ffca98',
        'on-secondary-container': '#7a532a',
        'on-surface-variant': '#42493e',
        'surface-container-low': '#f4f4f0',
        'outline-variant': '#c2c9bb',
        outline: '#72796e',
        'on-surface': '#1b1c1a',
        background: '#faf9f5',
        'primary-fixed': '#bcf0ae',
        'secondary-fixed': '#ffdcbd',
        'primary-fixed-dim': '#a1d494',
        'on-primary': '#ffffff',
      },
      fontFamily: {
        headline: ['Epilogue', 'sans-serif'],
        body: ['Manrope', 'sans-serif'],
      },
    },
  },
  plugins: [],
}