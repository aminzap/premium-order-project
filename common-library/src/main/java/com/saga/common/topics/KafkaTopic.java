package com.saga.common.topics;

public final class KafkaTopic {
    private KafkaTopic() {
    }

    // --- SAGA COMMUNICATION ---
    /**
     * Topic where 'order-service' publishes an event to start a new saga.
     * Consumed by: order-orchestrator
     */
    public static final String ORDER_CREATED = "order-created";

    /**
     * Topic for the orchestrator to send the *final* status (COMPLETED/CANCELLED)
     * back to the 'order-service'.
     * Consumed by: order-service
     */
    public static final String ORDER_STATUS_UPDATE = "order-status-update";


    // --- REPLIES (Participants -> Orchestrator) ---
    /**
     * Topic where 'customer-service' sends its reply.
     * Consumed by: order-orchestrator
     */
    public static final String CUSTOMER_REPLY = "customer-reply";

    /**
     * Topic where 'payment-service' sends its reply.
     * Consumed by: order-orchestrator
     */
    public static final String PAYMENT_REPLY = "payment-reply";

    /**
     * Topic where 'inventory-service' sends its reply.
     * Consumed by: order-orchestrator
     */
    public static final String INVENTORY_REPLY = "inventory-reply";

    /**
     * Topic where 'provisioning-service' sends its reply.
     * Consumed by: order-orchestrator
     */
    public static final String PROVISIONING_REPLY = "provisioning-reply";


    // --- COMMANDS (Orchestrator -> Participants) ---
    /**
     * Topic where 'order-orchestrator' sends commands to 'customer-service'.
     * Consumed by: customer-service
     */
    public static final String CUSTOMER_COMMANDS = "customer-commands";

    /**
     * Topic where 'order-orchestrator' sends commands to 'payment-service'.
     * Consumed by: payment-service
     */
    public static final String PAYMENT_COMMANDS = "payment-commands";

    /**
     * Topic where 'order-orchestrator' sends commands to 'inventory-service'.
     * Consumed by: inventory-service
     */
    public static final String INVENTORY_COMMANDS = "inventory-commands";

    /**
     * Topic where 'order-orchestrator' sends commands to 'provisioning-service'.
     * Consumed by: provisioning-service
     */
    public static final String PROVISIONING_COMMANDS = "provisioning-commands";

    /**
     * Topic where 'order-orchestrator' sends commands to 'notification-service'.
     * Consumed by: notification-service
     */
    public static final String NOTIFICATION_COMMANDS = "notification-commands";


    // --- COMPENSATION (Orchestrator -> Participants) ---
    /**
     * Topic for sending refund commands to 'payment-service'.
     * Consumed by: payment-service
     */
    public static final String PAYMENT_COMPENSATE = "payment-compensate";

    /**
     * Topic for sending inventory release commands to 'inventory-service'.
     * Consumed by: inventory-service
     */
    public static final String INVENTORY_COMPENSATE = "inventory-compensate";

    /**
     * Topic for sending de-provisioning commands to 'provisioning-service'.
     * Consumed by: provisioning-service
     */
    public static final String PROVISIONING_COMPENSATE = "provisioning-compensate";
}
