import {createRouter, createWebHistory} from 'vue-router';
import {useAuthStore} from "@/stores/auth.ts";

const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/',
            name: 'Home',
            component: () => import('@/pages/app/Home.vue'),
            meta: {
                requireAuth: true,
            },
            children: [
                {
                    path: 'profile/:id',
                    name: 'Profile',
                    component: () => import('@/pages/app/Profile.vue'),
                    meta: {
                        requireAuth: true,
                    }
                },
                {
                    path: 'playlist/:id',
                    name: 'Playlist',
                    component: () => import('@/pages/app/Playlist.vue'),
                    meta: {
                        requireAuth: true,
                    }
                },
                {
                    path: 'cards/:id',
                    name: 'Track',
                    component: () => import('@/pages/app/Track.vue'),
                    meta: {
                        requireAuth: true,
                    }
                },
                {
                    path: 'upload',
                    name: 'Upload',
                    component: () => import('@/pages/app/Upload.vue'),
                    meta: {
                        requireAuth: true,
                    }
                },
                {
                    path: 'play',
                    name: 'Play',
                    component: () => import('@/pages/app/Play.vue'),
                    meta: {
                        requireAuth: true,
                    }
                },
                {
                    path: 'search',
                    name: 'Search',
                    component: () => import('@/pages/app/Search.vue'),
                    meta: {
                        requireAuth: true,
                    }
                },
                {
                    path: 'library',
                    name: 'Library',
                    component: () => import('@/pages/app/Library.vue'),
                    meta: {
                        requireAuth: true
                    }
                },
                {
                    path: 'uploaded',
                    name: 'Uploaded',
                    component: () => import('@/pages/app/Uploaded.vue'),
                    meta: {
                        requireAuth: true,
                    }
                }
            ]
        },
        {
            path: '/admin',
            name: 'Admin',
            component: () => import('@/pages/admin/Admin.vue'),
            meta: {
                requireAuth: true,
            },
            children: [
                {
                    path: '',
                    name: 'AdminOverview',
                    component: () => import('@/pages/admin/AdminOverview.vue'),
                    meta: {
                        requireAuth: true,
                    }
                },
                {
                    path: 'music',
                    name: 'AdminMusic',
                    component: () => import('@/pages/admin/content/AdminMusic.vue'),
                    meta: {
                        requireAuth: true,
                    }
                },
                {
                    path: 'uploads',
                    name: 'AdminUploads',
                    component: () => import('@/pages/admin/content/AdminUploads.vue'),
                    meta: {
                        requireAuth: true
                    }
                },
                {
                    path: 'tags',
                    name: 'AdminTags',
                    component: () => import('@/pages/admin/content/AdminTags.vue'),
                    meta: {
                        requireAuth: true
                    }
                }
            ]
        }
    ]
});

router.beforeEach(async to => {
     const roles = to.meta.roles as string[] | undefined;
     const requireAuth  = to.meta.requireAuth;

     const auth = useAuthStore();
     await auth.init();

     if (requireAuth && !auth.authenticated) {
         await auth.login(to.fullPath);
         return false;
     }

     if (roles?.length) {
         const hasRole = roles.some(role => auth.hasRealmRole(role));
         if (!hasRole) {
             return false;
         }
     }

     return true;
});

export default router;