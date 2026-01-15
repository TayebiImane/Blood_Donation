"use client"

import { useEffect, useRef } from "react"
import { useRouter } from "next/navigation"
import { socket } from "@/lib/socket"

export default function ChatBroadcastProvider({
    children,
}: {
    children: React.ReactNode
}) {
    const router = useRouter()
    const refreshTimeout = useRef<NodeJS.Timeout | null>(null)

    useEffect(() => {
        socket.connect()

        const handler = () => {
            if (refreshTimeout.current) {
                clearTimeout(refreshTimeout.current)
            }

            refreshTimeout.current = setTimeout(() => {
                router.refresh()
            }, 100)
        }

        socket.on("chat_updated", handler)

        return () => {
            socket.off("chat_updated", handler)
            socket.disconnect()
            if (refreshTimeout.current) clearTimeout(refreshTimeout.current)
        }
    }, [router])

    return <>{children}</>
}
