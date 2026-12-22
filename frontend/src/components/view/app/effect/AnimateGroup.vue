<script setup lang="ts">

let leavingCount = 0;
let leavingGroup: HTMLElement | null = null;
let previousMinHeight = '';

function onBeforeTrackLeave(el: Element) {
    const item = el as HTMLElement;
    const group = item.parentElement;

    if (!group) return;

    const rect = item.getBoundingClientRect();
    const groupRect = group.getBoundingClientRect();

    if (leavingCount === 0) {
        leavingGroup = group;
        previousMinHeight = group.style.minHeight;
        group.style.minHeight = `${group.scrollHeight}px`;
    }

    leavingCount++;

    Object.assign(item.style, {
        position: 'absolute',
        top: `${rect.top - groupRect.top}px`,
        left: `${rect.left - groupRect.left}px`,
        width: `${rect.width}px`,
        height: `${rect.height}px`,
        margin: '0',
        pointerEvents: 'none',
    });
}

function onAfterTrackLeave() {
    leavingCount = Math.max(0, leavingCount - 1);

    if (leavingCount === 0 && leavingGroup) {
        leavingGroup.style.minHeight = previousMinHeight;
        leavingGroup = null;
    }
}
</script>

<template>
    <TransitionGroup
        tag="div"
        name="track"
        appear

        move-class="transition-transform duration-300 ease-in-out will-change-transform"

        enter-active-class="pointer-events-none transition-[filter,opacity,scale] duration-300 ease-in-out"
        enter-from-class="blur-lg opacity-0 scale-95"
        enter-to-class="blur-none opacity-100 scale-100"

        leave-active-class="absolute pointer-events-none transition-[filter,opacity,scale] duration-300 ease-in-out"
        leave-from-class="blur-none opacity-100 scale-100"
        leave-to-class="blur-lg opacity-0 scale-95"

        @before-leave="onBeforeTrackLeave"
        @after-leave="onAfterTrackLeave"
    >
        <slot/>
    </TransitionGroup>
</template>
