/** @type {import('tailwindcss').Config} */
module.exports = {
    content: [
        // Example content paths...
        "./public/**/*.html",
        "./src/**/*.{js,jsx,ts,tsx,vue}",
    ],
    // darkMode: false, // or 'media' or 'class'
    theme: {
        extend: {
            fontFamily:{
                barlow: ['Barlow', 'sans-serif'],
                jimNightshade: ['Jim Nightshade', 'cursive'],
                macondo: ['Macondo Swash Caps', 'cursive'],
                majorMono: ['Major Mono Display', 'monospace'],
                newRocker: ['New Rocker', 'cursive'],
                sail: ['Sail', 'cursive'],
                sankofa: ['Sankofa Display', 'cursive'],
                uncial: ['Uncial Antiqua', 'cursive'],
                vampiro: ['Vampiro One', 'cursive'],
            }
        },
    },
    variants: {
        extend: {},
    },
    plugins: [],
};
