import { Message } from "@/lib/types"
import SendMessageInputArea from "@/components/send-message-input-area"
import { BASE_API_URL } from "@/lib/constants"
import { format } from "date-fns";
import { getSession } from "@/lib/session";


export default async function ConversationPage({ params }: { params: Promise<{ slug: string }> }) {
    const slug = (await params).slug;

    const conversationId = Number(slug.split("-")[0]);
    const nameSlug = slug.split("-").slice(1).join("-");
    const name = decodeURIComponent(nameSlug)
        .split("-")
        .map(w => w.charAt(0).toUpperCase() + w.slice(1))
        .join(" ");

    const [session, messages] = await Promise.all([
        getSession(),
        fetch(BASE_API_URL + `/messages/conversation/${conversationId}`).then(res => res.json()).catch(() => []),
    ]);
    return (
        <div className="bg-white rounded-2xl shadow-lg border border-border flex flex-col overflow-hidden h-[65vh]">
            <div className="flex items-center justify-between p-6 border-b border-border bg-linear-to-r from-primary/10 to-secondary/10">
                <div className="flex items-center gap-3">
                    <div className="w-10 h-10 rounded-full bg-primary/20 flex items-center justify-center">
                        <span className="text-sm font-semibold text-primary">{name.slice(0, 2).toUpperCase()}</span>
                    </div>
                    <div>
                        <h3 className="font-semibold text-foreground">{name}</h3>
                    </div>
                </div>
            </div>

            <div className="flex-1 overflow-y-auto p-6 space-y-4">
                {messages.map((message: Message) => (
                    <div
                        key={message.id}
                        className={`flex ${message.senderRole === session?.user.role ? "justify-end" : "justify-start"}`}
                    >
                        <div
                            className={`max-w-xs px-4 py-3 rounded-xl ${message.senderRole === session?.user.role
                                ? "bg-primary text-white rounded-br-none"
                                : "bg-muted text-foreground rounded-bl-none"
                                }`}
                        >
                            <p className="text-sm">{message.text}</p>
                            <p
                                className={`text-xs mt-2 ${message.senderRole === session?.user.role ? "text-white/70" : "text-muted-foreground"
                                    }`}
                            >
                                {format(new Date(message.createdAt), 'hh:mm a')}
                            </p>
                        </div>
                    </div>
                ))}
                <div id="messages-end" />
            </div>

            <SendMessageInputArea conversationId={conversationId} role={session?.user.role} />
        </div>
    )
}
