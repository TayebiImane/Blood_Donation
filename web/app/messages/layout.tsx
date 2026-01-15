import ChatSocketProvider from "@/components/chat-socket-provider"
import { ConversationList } from "@/components/conversation-list"
import { BASE_API_URL } from "@/lib/constants"
import { getSession } from "@/lib/session"
import { Conversation } from "@/lib/types"
import { redirect } from "next/navigation"

export default async function MessagesLayout({
    children,
}: {
    children: React.ReactNode
}) {
    const session = await getSession()
    if (!session?.accessToken) redirect('/login')
    const conversations: Conversation[] = await fetch(`${BASE_API_URL}/conversations/user/${session.user.id}`, {
    }).then(res => res.json()).catch(() => []);
    conversations.sort((a, b) => {
        const aDate = new Date(a.createdAt).getTime();
        const bDate = new Date(b.createdAt).getTime();
        return bDate - aDate;
    });
    return (
        <div className="py-12">
            <div className="max-w-7xl mx-auto px-4 sm:px-6">
                <div className="mb-8">
                    <h1 className="text-3xl font-bold text-foreground">Messages</h1>
                    <p className="text-muted-foreground mt-2">Manage your conversations</p>
                </div>

                <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                    <div className="lg:col-span-1 h-[65vh]">
                        <ConversationList conversations={conversations} userRole={session.user.role} />
                    </div>

                    <div className="lg:col-span-2">
                        <ChatSocketProvider>
                            {children}
                        </ChatSocketProvider>
                    </div>
                </div>
            </div>
        </div>
    )
}