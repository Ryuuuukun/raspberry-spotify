import SockJS from 'sockjs-client';
import {Client, type IMessage, type StompSubscription} from "@stomp/stompjs";

import {useAuthStore} from "@/stores/auth.ts";

export type MessageCallback = (message: IMessage) => void;

class WebSocketService {
    public connected = false;
    public connecting = false;

    private client: Client | null = null;
    private subscriptions = new Map<string, MessageCallback>();
    private activeSubscription = new Map<string, StompSubscription>();

    async connect(): Promise<void> {
        if (this.client?.active || this.connecting) return;

        this.connecting = true;
        try {
            const auth = useAuthStore();
            const token = await auth.getAccessToken();
            if (!token) {
                console.warn('STOMP connection aborted: User is not authenticated or token is invalid');
                return;
            }

            const client = new Client({
                webSocketFactory: () => new SockJS('http://localhost:8080/ws'),

                connectHeaders: {
                    Authorization: `Bearer ${token}`,
                },

                reconnectDelay: 2000,
                maxReconnectDelay: 30000,

                heartbeatIncoming: 10000,
                heartbeatOutgoing: 10000,

                connectionTimeout: 10000,

                beforeConnect: async () => {
                    const currentToken = await auth.getAccessToken();
                    if (!currentToken) {
                        throw new Error('STOMP connection aborted: No valid access token');
                    }

                    client.connectHeaders = {
                        Authorization: `Bearer ${token}`,
                    }
                },
                onConnect: () => {
                    this.connected =  true;
                    this.connecting = false;

                    console.log('STOMP connected');
                    this.restoreSubscriptions();
                },
                onWebSocketClose: () => {
                    this.connected = false;
                    this.activeSubscription.clear();

                    console.log('STOMP disconnected');
                },
                onStompError: frame => {
                    console.error('STOMP error: ', frame.headers.message);
                },
                onDisconnect: () => {
                    this.connected = false;
                    this.activeSubscription.clear();
                },
                onWebSocketError: event => {
                    console.error('WebSocket error: ', event);
                }
            });

            this.client = client;
            client.activate();

            console.log('Socket connected');
        } catch (error) {
            this.connected = false;
            console.error('STOMP connection error:', error);
        }
    }

    async disconnect(): Promise<void> {
        console.log('Socket disconnected');

        this.connected = false;
        this.connecting = false;

        if (this.client) {
            await this.client.deactivate();

            this.activeSubscription.clear();
            this.subscriptions.clear();

            this.client = null;
        }
    }

    subscribe(topic: string, callback: MessageCallback): StompSubscription | undefined {
        this.subscriptions.set(topic, callback);
        if (!this.connected || !this.client) {
            return undefined;
        }

        return this.subscribeInternal(topic, callback);
    }

    private subscribeInternal(topic: string, callback: MessageCallback): StompSubscription | undefined {
        if (!this.client || !this.connected) {
            return undefined;
        }

        const existing = this.activeSubscription.get(topic);
        if (existing) {
            existing.unsubscribe();
            this.activeSubscription.delete(topic);
        }

        console.log('Subscribe: ', topic);

        const subscription = this.client.subscribe(
            topic,
            (message: IMessage) => callback(message)
        );
        this.activeSubscription.set(topic, subscription);

        return subscription;
    }

    private restoreSubscriptions(): void {
        this.activeSubscription.clear();
        this.subscriptions.forEach((callback, topic) => {
            this.subscribeInternal(topic, callback);
        });
    }

    unsubscribe(topic: string): void {
        const subscription = this.activeSubscription.get(topic);
        if (subscription) {
            subscription.unsubscribe();
            this.activeSubscription.delete(topic);
        }

        this.subscriptions.delete(topic);
    }
}

export const socket = new WebSocketService();
