"use client"

import { useState } from "react"
import Link from "next/link"
import { MessageCircle, Search } from "lucide-react"
import { Input } from "@/components/ui/input"
import { useParams } from "next/navigation"
import { Conversation, Role } from "@/lib/types"
import { formatDistance } from "date-fns"

export function ConversationList({ conversations, userRole }: { conversations: Conversation[], userRole: Role }) {
    const [searchQuery, setSearchQuery] = useState("")
    const { slug } = useParams()
    const id = typeof slug === "string" ? slug.split("-")[0] : null;
    const filteredConversations = conversations.filter((conv) =>
        conv.receiver.name.toLowerCase().includes(searchQuery.toLowerCase()),
    )
    const handleCreateCodedURL = (conversationId: number, name: string) => {
        const encodedName = encodeURIComponent(name.replace(/\s+/g, '-').toLowerCase());
        return `/messages/${conversationId}-${encodedName}`;
    }
    return (
        <div className="flex flex-col h-full bg-white rounded-2xl shadow-lg border border-border overflow-hidden">
            <div className="p-6 border-b border-border bg-linear-to-r from-primary/10 to-secondary/10">
                <div className="relative">
                    <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-muted-foreground" />
                    <Input
                        placeholder="Search conversations..."
                        value={searchQuery}
                        onChange={(e) => setSearchQuery(e.target.value)}
                        className="pl-10 bg-white border-border focus:ring-2 focus:ring-primary/20"
                    />
                </div>
            </div>

            <div className="flex-1 overflow-y-auto">
                {filteredConversations.length === 0 ? (
                    <div className="flex flex-col items-center justify-center h-full p-8 text-center">
                        <MessageCircle className="w-16 h-16 text-muted-foreground/20 mb-4" />
                        <p className="text-muted-foreground mb-2">No conversations found</p>
                        <p className="text-sm text-muted-foreground/70">
                            {searchQuery ? "Try a different search term" : "Start a conversation by messaging a hospital"}
                        </p>
                    </div>
                ) : (
                    filteredConversations.map((conversation) => (
                        <Link
                            key={conversation.id}
                            href={handleCreateCodedURL(conversation.id, (userRole === "hospital" ? conversation.sender : conversation.receiver).name)}
                            className={`block border-b border-border transition-all duration-200 hover:bg-secondary ${Number(id) === conversation.id ? "bg-secondary border-primary" : ""
                                }`}
                        >
                            <div className="p-4 flex items-start gap-4">
                                <div className="w-12 h-12 rounded-full bg-primary/20 flex items-center justify-center shrink-0">
                                    <span className="text-sm font-semibold text-primary">{(userRole === "hospital" ? conversation.sender : conversation.receiver).name.slice(0, 2).toUpperCase()}</span>
                                </div>

                                <div className="flex-1 min-w-0">
                                    <div className="flex items-center justify-between gap-2 mb-1">
                                        <h3 className={`font-semibold text-foreground truncate`}>
                                            {(userRole === "hospital" ? conversation.sender : conversation.receiver).name}
                                        </h3>
                                        <span
                                            className={`text-xs whitespace-nowrap text-muted-foreground`}
                                        >
                                            {formatDistance(new Date(conversation.createdAt), new Date(), { addSuffix: true })}
                                        </span>
                                    </div>
                                    <p className="text-sm text-muted-foreground truncate">{conversation.lastMessage}</p>
                                </div>
                            </div>
                        </Link>
                    ))
                )}
            </div>
        </div>
    )
}
