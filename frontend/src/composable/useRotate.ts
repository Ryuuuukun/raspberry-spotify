import {onUnmounted, ref} from "vue";

export interface RotateOptions {
    maxTilt?:     number;
    perspective?: number;
    speed?:       number;
}

export function useRotate(options: RotateOptions = {}) {
    const {
        maxTilt = 15,
        perspective = 1000,
        speed = 300,
    } = options;

    const rx = ref(0);
    const ry = ref(0);
    const hovering = ref(false);

    let target: HTMLElement | null = null;
    let controller: AbortController | null = null;

    function onMouseEnter() {
        hovering.value = true;
        if (target) {
            target.style.transition = `transform ${speed / 3}ms ease-out`;
        }
    }

    function onMouseLeave() {
        hovering.value = false;
        rx.value = 0;
        ry.value = 0;

        if (target) {
            target.style.transition = `transform ${speed}ms ease-out`;
            target.style.transform = `perspective(${perspective}px) rotateX(0deg) rotateY(0deg)`;
        }
    }

    function onMouseMove(e: MouseEvent) {
        if (!target) return;

        const rect = target.getBoundingClientRect();

        const cx = rect.left + rect.width / 2;
        const cy = rect.top + rect.height / 2;

        const px = (e.clientX - cx) / (rect.width / 2);
        const py = (e.clientY - cy) / (rect.height / 2);

        const clx = Math.max(-1, Math.min(1, px));
        const cly = Math.max(-1, Math.min(1, py));

        rx.value = Number((-cly * maxTilt).toFixed(2));
        ry.value = Number((clx  * maxTilt).toFixed(2));

        target.style.transform = `perspective(${perspective}px) rotateX(${rx.value}deg) rotateY(${ry.value}deg)`;
    }

    function set(element: HTMLElement) {
        target = element;
        controller = new AbortController();

        target.style.willChange = 'transform';

        target.addEventListener('mouseenter', onMouseEnter, { signal: controller.signal });
        target.addEventListener('mouseleave', onMouseLeave, { signal: controller.signal });
        target.addEventListener('mousemove', onMouseMove, { signal: controller.signal });
    }

    function cleanup() {
        if (controller) {
            controller.abort();
        }
    }

    onUnmounted(cleanup);

    return {
        set
    }
}