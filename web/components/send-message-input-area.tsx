"use client"

import { useEffect, useState } from "react"
import { Input } from "./ui/input"
import { Button } from "./ui/button"
import { Loader, Send } from "lucide-react"
import { toast } from "sonner"
import { BASE_API_URL } from "@/lib/constants"
import { Role } from "@/lib/types"
import { useRouter } from "next/navigation"
import { socket } from "@/lib/socket"


export default function SendMessageInputArea({ conversationId, role }: { conversationId: number, role: Role | undefined }) {
    const [inputValue, setInputValue] = useState("")
    const [loading, setLoading] = useState(false)
    const router = useRouter()

    const scrollToBottom = () => {
        const anchor = document.getElementById("messages-end")
        if (!anchor) return

        anchor.scrollIntoView({
            behavior: "smooth",
            block: "end",
        })
    }

    const handleSendMessage = async () => {
        if (!inputValue.trim()) return
        try {
            const res = await fetch(BASE_API_URL + `/messages`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({
                    conversationId,
                    senderRole: role,
                    text: inputValue.trim(),
                }),
            })
            if (!res.ok) {
                toast.error("Failed to send message. Please try again.")
                return
            }
            setInputValue("")
            socket.emit("chat_updated")
            router.refresh()
            setTimeout(scrollToBottom, 100)

        } catch {
            toast.error("Failed to send message. Please try again.")
        } finally {
            setLoading(false)
        }
    }

    const handleKeyPress = (e: React.KeyboardEvent) => {
        if (e.key === "Enter" && !e.shiftKey) {
            e.preventDefault()
            handleSendMessage()
        }
    }

    useEffect(() => {
        scrollToBottom()
    }, [])
    return (
        <div className="p-6 border-t border-border bg-background">
            <div className="flex items-center gap-2">
                <Input
                    type="text"
                    value={inputValue}
                    onChange={(e) => setInputValue(e.target.value)}
                    onKeyPress={handleKeyPress}
                    placeholder="Type a message..."
                    className="flex-1 border-2 py-5 border-border"
                />
                <Button
                    onClick={handleSendMessage}
                    disabled={!inputValue.trim() || loading}
                    className="bg-primary hover:bg-primary/90 text-white px-4 py-5"
                >
                    {loading ? <Loader className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
                </Button>
            </div>
        </div>
    )
}