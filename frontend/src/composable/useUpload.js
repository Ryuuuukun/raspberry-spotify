import { z } from 'zod';

export function useUpload() {
    const fileSchema = z.custom(file => file instanceof File, {
        message: 'Выберите файл композиции'
    });

    const trackSchema = z.object({
        title: z.string()
            .trim()
            .min(2, 'Название должно содержать минимум 2 символа')
            .max(255, 'Максимум 100 символов'),
        description: z.string()
            .trim()
            .max(255, 'Максимум 100 символов')
            .optional()
            .default(''),
        audioUrl: z.string()
    });

    return {
        fileSchema,
        trackSchema,
    };
}