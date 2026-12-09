package com.rasberryspotify.search.websocket;

import com.rasberryspotify.core.realtime.DeliveryEvent;
import com.rasberryspotify.core.realtime.DeliveryEventPublisher;
import com.rasberryspotify.core.realtime.DeliveryEventTarget;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WebSocketDeliveryService implements DeliveryEventPublisher {

    @Override
    public void publish(DeliveryEventTarget target, DeliveryEvent event) {

    }
}
