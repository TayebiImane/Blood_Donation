"use client";

import { useRouter } from "next/navigation";
import { Button } from "./ui/button";
import { useState } from "react";
import { API_URL } from "@/lib/constants";
import { toast } from "sonner";
import { Loader } from "lucide-react";

export default function DonateButton({ userId, requestId }: { userId: number | undefined, requestId: number }) {
    const router = useRouter();
    const [loading, setLoading] = useState(false);
    const handleDonate = async () => {
        if (!userId) {
            router.push("/login");
            return;
        }
        try {
            const res = await fetch(API_URL + "/donations", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    userId,
                    annonceId: requestId
                })
            });
            if (!res.ok) {
                toast.error("Failed to register your donation. Please try again.");
                return;
            }
            toast.success("Thank you for registering your donation!");
        } catch {
            toast.error("An error occurred. Please try again.");
        } finally {
            setLoading(false);
        }
    }
    return (
        <Button disabled={loading} onClick={handleDonate} className="w-full bg-primary hover:bg-primary/90 text-white">{loading ? <><Loader className="animate-spin" />Loading</> : "I Want to Donate"}</Button>
    );
}