"use client";

import { useRouter } from "next/navigation";
import { Button } from "./ui/button";
import { useState } from "react";
import { BASE_API_URL } from "@/lib/constants";
import { toast } from "sonner";
import { Loader } from "lucide-react";

export default function MessageCoordinatorBtn({ senderId, receiverName, receiverId }: { senderId: number | undefined; receiverName: string; receiverId: number }) {
    const router = useRouter();
    const [loading, setLoading] = useState(false);
    const handleCreaateConversation = async () => {
        if (!senderId) {
            router.push("/login");
            return;
        }
        try {
            setLoading(true);
            const res = await fetch(BASE_API_URL + "/conversations", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    senderId,
                    receiverId
                })
            });
            if (!res.ok) {
                toast.error("Failed to create conversation");
                return;
            }
            const data = await res.json();
            router.push(`/messages/${data.id}-${receiverName}`);
        } catch {
            toast.error("An error occurred while creating the conversation");
        } finally {
            setLoading(false);
        }
    }
    return (
        <Button variant={"outline"} disabled={loading} onClick={handleCreaateConversation} className="w-full">{loading ? <><Loader className=" animate-spin" /> Loading...</> : "Message Coordinator"}</Button>
    );
}