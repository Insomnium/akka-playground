package net.ins.akka.playground.actor

import akka.actor.AbstractActor

class AuditActor : AbstractActor() {

    override fun createReceive(): Receive = receiveBuilder()
        .match(AuditRequest::class.java) { message ->
            println("Audit record: $message")
        }
        .build()

    data class AuditRequest(val log: String)
}