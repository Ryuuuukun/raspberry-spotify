import SockJS from 'sockjs-client';
import {Client, type IMessage, type StompSubscription} from '@stomp/stompjs';

import {useAuthStore} from '@/stores/auth.ts';

export type MessageCallback = (message: IMessage) => void;

export interface WebSocketSubscription {
    unsubscribe(): void;
}

interface DestinationSubscription {
    listeners: Map<symbol, MessageCallback>;
    stompSubscription?: StompSubscription;
}

class WebSocketService {
    public connected = false;
    public connecting = false;

    private client: Client | null = null;
    private subscriptions = new Map<string, DestinationSubscription>();

    async connect(): Promise<void> {
        if (this.client?.active || this.connecting) return;

        this.connecting = true;

        try {
            const auth = useAuthStore();
            const token = await auth.getAccessToken();

            if (!token) {
                console.warn('STOMP connection aborted: user is not authenticated or token is invalid');
                return;
            }

            let client!: Client;
            client = new Client({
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
                    this.connecting = true;

                    const currentToken = await auth.getAccessToken();
                    if (!currentToken) {
                        this.connecting = false;
                        throw new Error('STOMP connection aborted: no valid access token');
                    }

                    client.connectHeaders = {
                        Authorization: `Bearer ${currentToken}`,
                    };
                },
                onConnect: () => {
                    this.connected = true;
                    this.connecting = false;

                    console.log('STOMP connected');
                    this.restoreSubscriptions();
                },
                onWebSocketClose: () => {
                    this.connected = false;
                    this.connecting = false;
                    this.clearStompSubscriptions();

                    console.log('STOMP disconnected');
                },
                onStompError: frame => {
                    console.error('STOMP error:', frame.headers.message);
                },
                onDisconnect: () => {
                    this.connected = false;
                    this.connecting = false;
                    this.clearStompSubscriptions();
                },
                onWebSocketError: event => {
                    console.error('WebSocket error:', event);
                },
            });

            this.client = client;
            client.activate();
        } catch (error) {
            this.connected = false;
            this.connecting = false;
            console.error('STOMP connection error:', error);
        } finally {
            if (!this.client?.active) {
                this.connecting = false;
            }
        }
    }

    async disconnect(): Promise<void> {
        console.log('Socket disconnected');

        this.connected = false;
        this.connecting = false;

        const client = this.client;
        this.client = null;

        if (client) {
            await client.deactivate();
        }

        this.clearStompSubscriptions();
        this.subscriptions.clear();
    }

    subscribe(destination: string, callback: MessageCallback): WebSocketSubscription {
        let destinationSubscription = this.subscriptions.get(destination);

        if (!destinationSubscription) {
            destinationSubscription = {
                listeners: new Map<symbol, MessageCallback>(),
            };
            this.subscriptions.set(destination, destinationSubscription);
        }

        const listenerId = Symbol(destination);
        destinationSubscription.listeners.set(listenerId, callback);
        this.ensureStompSubscription(destination, destinationSubscription);

        let subscribed = true;
        return {
            unsubscribe: () => {
                if (!subscribed) return;
                subscribed = false;
                this.removeListener(destination, listenerId);
            },
        };
    }

    unsubscribe(destination: string): void {
        const subscription = this.subscriptions.get(destination);
        if (!subscription) return;

        subscription.stompSubscription?.unsubscribe();
        this.subscriptions.delete(destination);
    }

    private ensureStompSubscription(
        destination: string,
        destinationSubscription: DestinationSubscription,
    ): void {
        if (!this.client || !this.connected || destinationSubscription.stompSubscription) {
            return;
        }

        console.log('Subscribe:', destination);

        destinationSubscription.stompSubscription = this.client.subscribe(
            destination,
            (message: IMessage) => {
                for (const listener of [...destinationSubscription.listeners.values()]) {
                    try {
                        listener(message);
                    } catch (error) {
                        console.error(`WebSocket listener failed for ${destination}:`, error);
                    }
                }
            },
        );
    }

    private removeListener(destination: string, listenerId: symbol): void {
        const destinationSubscription = this.subscriptions.get(destination);
        if (!destinationSubscription) return;

        destinationSubscription.listeners.delete(listenerId);

        if (destinationSubscription.listeners.size === 0) {
            destinationSubscription.stompSubscription?.unsubscribe();
            this.subscriptions.delete(destination);
        }
    }

    private restoreSubscriptions(): void {
        for (const [destination, subscription] of this.subscriptions) {
            subscription.stompSubscription = undefined;
            this.ensureStompSubscription(destination, subscription);
        }
    }

    private clearStompSubscriptions(): void {
        for (const subscription of this.subscriptions.values()) {
            subscription.stompSubscription = undefined;
        }
    }
}

export const socket = new WebSocketService();
