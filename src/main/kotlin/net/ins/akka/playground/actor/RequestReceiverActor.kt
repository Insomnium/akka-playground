package net.ins.akka.playground.actor

import akka.actor.AbstractActor
import akka.actor.ActorRef
import akka.actor.Props
import akka.pattern.Patterns
import net.ins.akka.playground.logger
import java.time.Duration

class RequestReceiverActor : AbstractActor(){

    private lateinit var processorActorRef: ActorRef
    private lateinit var auditActor: ActorRef

    override fun preStart() {
        super.preStart()
        processorActorRef = context.actorOf(Props.create(ProcessorActor::class.java), "processor")
        auditActor = context.actorOf(Props.create(AuditActor::class.java), "audit")
    }

    override fun createReceive(): Receive = receiveBuilder()
        .match(Request::class.java) { request ->
            logger.info("Received request: $request")
            val processorFuture = Patterns.ask(
                processorActorRef,
                ProcessorActor.ProcessMessageRequest(request.input),
                Duration.ofSeconds(1),
            ).thenApply { it as ProcessorActor.ProcessMessageResponse }

            processorFuture.whenComplete { result, ex ->
                if (ex != null) {
                    logger.error("Failed to process request: $request", ex)
                } else {
                    logger.info("Received processed result: $result")
                    auditActor.tell(AuditActor.AuditRequest(result.text), self)
                }
            }
        }
        .matchAny { m -> logger.warn(m.toString()) }
        .build()



    data class Request(val input: String)
}