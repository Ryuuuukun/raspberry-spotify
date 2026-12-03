import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "../stores/auth";

const routes = [
    {
        path: '/',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: {
            requiresAuth: true
        },
        children: [
            {
                path: '/profile',
                name: 'Profile',
                component: () => import('@/views/Profile.vue'),
                meta: {
                    requiresAuth: true
                }
            },
            {
                path: '/playlist/:id',
                name: 'Playlist',
                component: () => import('@/pages/Playlist.vue'),
                meta: {
                    requiresAuth: true
                }
            },
            {
                path: '/upload',
                name: 'LoadTrack',
                component: () => import('@/pages/Upload.vue'),
                meta: {
                    requiresAuth: true
                }
            },
            {
                path: '/play',
                name: 'Play',
                component: () => import('@/pages/Play.vue'),
                meta: {
                    requiresAuth: true
                }
            }
        ]
    },
    {
        path: '/settings',
        name: 'Settings',
        component: () => import('@/views/Settings.vue'),
        meta: {
            requiresAuth: true
        }
    },
    {
        path: '/admin',
        name: 'Admin',
        component: () => import('@/pages/Admin.vue'),
        meta: {
            requiresAuth: true
        }
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

router.beforeEach(async (to, from, next) => {
    const authStore = useAuthStore();

    if (to.meta.requiresAuth) {
        if (!authStore.isAuthenticated) {
            authStore.login({ redirectUri: window.location.origin + to.fullPath });
        } else {
            next();
        }
    } else {
        next();
    }
});

export default router;
