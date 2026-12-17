package link.greendrop.autoprefix.log

/**
 * [enabled] が false の間は書かない [EventLog]。オフにしても、これまでの記録は残る（消すのは [clear] だけ）。
 * 読み取りと消去は [enabled] に関係なく働く。
 */
class GatedEventLog(private val delegate: EventLog, private val enabled: () -> Boolean) : EventLog {

    override fun append(message: String) {
        if (enabled()) delegate.append(message)
    }

    override fun read(): List<EventLog.Entry> = delegate.read()

    override fun clear() = delegate.clear()
}
