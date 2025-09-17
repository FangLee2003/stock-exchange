/** @type {import('tailwindcss').Config} */
module.exports = {
    important: true,
    content: [
        './src/**/*.{components,ts,jsx,tsx,mdx}',
        './shared/**/*.{components,ts,jsx,tsx,mdx}',
    ],
    theme: {
        container: {
            center: true
        },
        keyframes: {
            pulse: {
                '0%': {left: '-100%'},
                '50%': {left: '100%'},
                '100%': {left: '-100%'},
            },
            spin: {
                'from': {
                    transform: 'rotate(0deg)',
                },
                'to': {
                    transform: 'rotate(360deg)',
                }
            }
        },
        animation: {
            pulse: 'pulse 3s linear infinite',
            spin: 'spin 1s linear infinite'
        },
        extend: {
            screens: {
                'xs': '425px',
                // => @media (min-width: 425px) { ... }

                'sm': '640px',
                // => @media (min-width: 640px) { ... }

                'md': '768px',
                // => @media (min-width: 768px) { ... }

                'lg': '1024px',
                // => @media (min-width: 1024px) { ... }

                'xl': '1280px',
                // => @media (min-width: 1280px) { ... }

                '2xl': '1536px',
                // => @media (min-width: 1536px) { ... }

                'max_xs': {'max': '425px'},
                // => @media (max-width: 425px) { ... }

                'max_sm': {'max': '640px'},
                // => @media (max-width: 640px) { ... }

                'max_md': {'max': '768px'},
                // => @media (max-width: 640px) { ... }

                'max_lg': {'max': '1024px'},
                // => @media (max-width: 640px) { ... }

                'max_xl': {'max': '1280px'},
                // => @media (max-width: 640px) { ... }

                'max_2xl': {'max': '1536px'},
                // => @media (max-width: 640px) { ... }
            },
            colors: {
                'primary': '#1D96F9',
                'secondary': '#4AC09C',
                'accent': '#F46D75',
                'light': '#F0F1F5',
                'dark': '#2f3b54',
                'header': '#0C263A',
                'normal': '#79848B',
                'trade-primary': '#191F2C',
                'trade-dark': '#272d3a',
                'trade-secondary': '#323948',
                'trade-accent': '#323948',
                'trade-outline': '#3e4556'
            },
            backgroundImage: {
                'gradient-radial': 'radial-gradient(var(--tw-gradient-stops))',
                'gradient-conic':
                    'conic-gradient(from 180deg at 50% 50%, var(--tw-gradient-stops))',
                'footer': "url('../../public/footer-background.jpg')",
            },
            gridTemplateColumns: {
                // Simple 16 column grid
                '14': 'repeat(14, minmax(0, 1fr))',
            }
        },
    },
    plugins: [],
}
