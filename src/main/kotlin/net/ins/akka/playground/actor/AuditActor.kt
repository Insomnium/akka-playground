package net.ins.akka.playground.actor

import akka.actor.AbstractActor
import net.ins.akka.playground.logger

class AuditActor : AbstractActor() {

    override fun createReceive(): Receive = receiveBuilder()
        .match(AuditRequest::class.java) { message ->
            logger.info("Audit record: $message")
        }
        .build()

    data class AuditRequest(val log: String)
}