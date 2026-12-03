import {Clock8Icon, EighthNotesIcon, HomeIcon, UserRoundStarIcon, UsersRoundIcon} from "@lucide/vue";

export const ADMIN_MENU_ITEMS = [
    {
        name: 'Основное',
        items: [
            {
                label: 'Главная',
                to: 'Dashboard',
                icon: HomeIcon
            }
        ]
    },
    {
        name: 'Пользователи',
        items: [
            {
                label: 'Пользователи',
                to: 'DashboardUsers',
                icon: UsersRoundIcon
            },
            {
                label: 'Роли',
                to: 'DashboardRoles',
                icon: UserRoundStarIcon
            }
        ]
    },
    {
        name: 'Модерация',
        items: [
            {
                label: 'Контент',
                to: 'DashboardContent',
                icon: EighthNotesIcon
            },
            {
                label: 'Журнал аудита',
                to: 'DashboardHistory',
                icon: Clock8Icon
            }
        ]
    }
];