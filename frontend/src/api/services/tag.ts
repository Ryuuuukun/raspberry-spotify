import type {Tag} from "@/types/tag.ts";
import client from "@/api/axios.ts";

export const API_TAG_URL = '/api/tags';

export function useTag() {
    async function all(): Promise<Tag[]> {
        return (await client.get(API_TAG_URL)).data as Tag[];
    }

    async function create(request: Tag): Promise<Tag> {
        return (await client.post(API_TAG_URL, request)).data as Tag;
    }

    return {
        all,
        create
    };
}