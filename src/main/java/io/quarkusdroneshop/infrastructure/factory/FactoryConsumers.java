package io.quarkusdroneshop.infrastructure.factory;

import io.smallrye.reactive.messaging.annotations.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.avro.generic.GenericRecord;
import org.eclipse.microprofile.reactive.messaging.Incoming;

/** 生産管理と工場からの受信。失敗したメッセージは DLQ に退避する (application.properties)。 */
@ApplicationScoped
public class FactoryConsumers {

    @Inject
    FactoryService service;

    @Inject
    FactoryRelay relay;

    @Inject
    tools.jackson.databind.ObjectMapper mapper;

    /** 本社からの再投入の依頼: {"requestId":..., "orderId":...} */
    @Incoming("resubmit-request")
    @Blocking
    public void resubmit(String payload) {
        tools.jackson.databind.JsonNode request = mapper.readTree(payload);
        String requestId = request.path("requestId").asString("");
        String orderId = request.path("orderId").asString("");
        if (requestId.isEmpty() || orderId.isEmpty()) {
            return;
        }
        service.onResubmit(requestId, orderId);
        relay.flush();
    }

    @Incoming("production-order-reply")
    @Blocking
    public void reply(GenericRecord record) {
        service.onReply(record);
        relay.flush();
    }

    @Incoming("production-plan")
    @Blocking
    public void plan(GenericRecord record) {
        service.onPlan(record);
        relay.flush();
    }

    @Incoming("process-progress")
    @Blocking
    public void progress(GenericRecord record) {
        service.onProgress(record);
        relay.flush();
    }

    @Incoming("production-result")
    @Blocking
    public void result(GenericRecord record) {
        service.onResult(record);
        relay.flush();
    }
}
