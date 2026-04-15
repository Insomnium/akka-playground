package net.ins.akka.playground.actor

import akka.actor.AbstractActor
import akka.actor.ActorRef
import akka.actor.Props

class RequestReceiverActor : AbstractActor(){

    private lateinit var processorActorRef: ActorRef

    override fun preStart() {
        super.preStart()
        processorActorRef = context.actorOf(Props.create(ProcessorActor::class.java), "processor")
    }

    override fun createReceive(): Receive = receiveBuilder()
        .match(Request::class.java) { request ->
            println("Received request: $request")
            processorActorRef.tell(ProcessorActor.ProcessMessageRequest(request.input), self())
        }
        .matchAny { m -> println(m) }
        .build()

    data class Request(val input: String)
}