package net.ins.akka.playground.system

import akka.actor.AbstractActor
import akka.actor.Props
import net.ins.akka.playground.actor.AuditActor
import net.ins.akka.playground.actor.ProcessorActor
import net.ins.akka.playground.actor.RequestReceiverActor
import net.ins.akka.playground.logger

class ApplicationSupervisor : AbstractActor() {

    companion object {

        @JvmStatic
        fun props(): Props = Props.create(ApplicationSupervisor::class.java)
    }

    override fun preStart() {
        super.preStart()
        context.actorOf(Props.create(RequestReceiverActor::class.java), "requestReceiver")
        context.actorOf(Props.create(ProcessorActor::class.java), "processor")
        context.actorOf(Props.create(AuditActor::class.java), "audit")
    }

    override fun createReceive(): Receive = receiveBuilder()
        .matchAny { m -> logger.error("Received unknown message: $m") }
        .build()

    override fun postStop() {
        super.postStop()
        logger.info("Application supervisor terminated")
    }
}