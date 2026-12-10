<template>
    <Transition
        enter-active-class="transition-[grid-template-rows,opacity,filter] duration-400 ease-[cubic-bezier(0.25,1,0.5,1)]"
        leave-active-class="transition-[grid-template-rows,opacity,filter] duration-400 ease-[cubic-bezier(0.4,0,0.2,1)]"
        enter-from-class="grid-rows-[0fr] opacity-0 blur-2xl"
        enter-to-class="grid-rows-[1fr] opacity-100 blur-none"
        leave-from-class="grid-rows-[1fr] opacity-100 blur-none"
        leave-to-class="grid-rows-[0fr] opacity-0 blur-sm"
    >
        <slot/>
    </Transition>
</template>
