package net.ins.akka.playground.actor

import akka.actor.AbstractActor
import akka.actor.ActorRef
import akka.actor.Props

class ProcessorActor : AbstractActor() {

    private lateinit var auditActorRef: ActorRef

    override fun preStart() {
        super.preStart()
        auditActorRef = context.actorOf(Props.create(AuditActor::class.java), "audit")
    }

    override fun createReceive(): Receive = receiveBuilder()
        .match(ProcessMessageRequest::class.java) { message ->
            val transformed = message.message.uppercase()
            println("Processor: ${message.message} -> $transformed")
            auditActorRef.tell(AuditActor.AuditRequest(transformed), self())
        }
        .build()

    data class ProcessMessageRequest(val message: String)

    data class ProcessMessageResponse(val text: String)
}