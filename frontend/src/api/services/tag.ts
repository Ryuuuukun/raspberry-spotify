import type {Tag, TagCreate} from "@/types/tag.ts";
import {client} from "@/api/axios.ts";

export const API_TAG_URL = '/api/tags';

export function useTag() {
    async function all(): Promise<Tag[]> {
        return (await client.get<Tag[]>(API_TAG_URL)).data;
    }

    async function create(request: TagCreate): Promise<Tag> {
        return (await client.post<Tag>(API_TAG_URL, request)).data;
    }

    return {
        all,
        create
    };
}