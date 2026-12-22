<template>
    <svg viewBox="0 0 300 300" width="300" height="300">
        <defs>
            <linearGradient id="icon-grad" x1="50%" y1="100%" x2="50%" y2="0%">
                <stop offset="0%" stop-color="#6F86FF" />
                <stop offset="50%" stop-color="#B95EFF" />
                <stop offset="100%" stop-color="#7685FF" />
            </linearGradient>
            <linearGradient id="arrow-grad" x1="50%" y1="100%" x2="50%" y2="0%">
                <stop offset="0%" stop-color="#6F86FF" />
                <stop offset="55%" stop-color="#C855FF" />
                <stop offset="100%" stop-color="#A865FF" />
            </linearGradient>
        </defs>
        <rect width="300" height="300" fill="#232055" />
        <path d="M 110 202 A 66 66 0 1 1 190 202"
              fill="none"
              stroke="url(#icon-grad)"
              stroke-width="14"
              stroke-linecap="round" />
        <path d="M 150 210 L 150 128 M 126 151 L 150 127 L 174 151"
              fill="none"
              stroke="url(#arrow-grad)"
              stroke-width="14"
              stroke-linecap="round"
              stroke-linejoin="round" />
    </svg>
</template>
