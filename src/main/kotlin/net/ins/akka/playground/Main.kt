package net.ins.akka.playground

import akka.actor.ActorRef
import akka.actor.ActorSystem
import com.typesafe.config.ConfigFactory
import net.ins.akka.playground.actor.RequestReceiverActor
import net.ins.akka.playground.system.ApplicationSupervisor

fun main() {
    println("Hello Akka!")

    val system: ActorSystem = ActorSystem.create(
        "playground",
        ConfigFactory.load().getConfig("playground")
    )

    val supervisor = system.actorOf(ApplicationSupervisor.props(), "applicationSupervisor")

    val requestReceiver = system.actorSelection("/user/applicationSupervisor/requestReceiver")
    requestReceiver.tell(RequestReceiverActor.Request("Hello there"), ActorRef.noSender())

    Thread.sleep(2000)
    system.terminate()
}