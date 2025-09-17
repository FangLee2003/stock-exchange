/** @type {import('tailwindcss').Config} */
module.exports = {
    important: true,
    content: [
        './src/**/*.{components,ts,jsx,tsx,mdx}',
        './shared/**/*.{components,ts,jsx,tsx,mdx}',
    ],
    theme: {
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
            },
            backgroundImage: {
                'gradient-radial': 'radial-gradient(var(--tw-gradient-stops))',
                'gradient-conic':
                    'conic-gradient(from 180deg at 50% 50%, var(--tw-gradient-stops))',
                'footer': "url('../../public/footer-background.jpg')"
            },
        },
    },
    plugins: [],
}
