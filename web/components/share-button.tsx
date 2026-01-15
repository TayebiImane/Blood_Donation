"use client"

import { useState } from 'react'
import { Button } from './ui/button'
import { Copy, Facebook, Share2, Twitter } from 'lucide-react'
import { toast } from 'sonner'


export default function ShareButton() {
    const [showShareModal, setShowShareModal] = useState(false)
    const shareUrl = typeof window !== "undefined" ? window.location.href : "";

    const handleFacebookShare = () => {
        const facebookUrl = `https://www.facebook.com/sharer/sharer.php?u=${encodeURIComponent(shareUrl)}`
        window.open(facebookUrl, "_blank", "noopener,noreferrer")
    }

    const handleTwitterShare = () => {
        const text = "Urgent blood request – please help by sharing!"
        const twitterUrl = `https://twitter.com/intent/tweet?url=${encodeURIComponent(
            shareUrl
        )}&text=${encodeURIComponent(text)}`
        window.open(twitterUrl, "_blank", "noopener,noreferrer")
    }
    const handleCopyLink = () => {
        navigator.clipboard.writeText(shareUrl)
        toast.success("Link copied to clipboard!")
    }

    return (
        <div>
            <Button
                variant="outline"
                className="w-full gap-2 bg-transparent"
                onClick={() => setShowShareModal(true)}
            >
                <Share2 className="w-4 h-4" />
                Share Request
            </Button>

            {/* Share Modal */}
            {showShareModal && (
                <div className="fixed inset-0 bg-black/50 flex items-center justify-center p-4 z-50">
                    <div className="bg-white rounded-2xl shadow-2xl max-w-sm w-full p-8">
                        <h2 className="text-2xl font-bold mb-4">Share Request</h2>
                        <p className="text-muted-foreground mb-6">Help spread the word about this urgent blood request</p>

                        <div className="space-y-3">
                            <button onClick={handleFacebookShare} className="cursor-pointer w-full flex items-center justify-center gap-2 py-3 border border-border rounded-lg hover:bg-muted transition-colors">
                                <Facebook className="w-5 h-5 text-blue-600" />
                                Share on Facebook
                            </button>
                            <button onClick={handleTwitterShare} className="cursor-pointer w-full flex items-center justify-center gap-2 py-3 border border-border rounded-lg hover:bg-muted transition-colors">
                                <Twitter className="w-5 h-5 text-blue-400" />
                                Share on Twitter
                            </button>
                            <button onClick={handleCopyLink} className="cursor-pointer w-full flex items-center justify-center gap-2 py-3 border border-border rounded-lg hover:bg-muted transition-colors">
                                <Copy className="w-5 h-5 text-green-700" />
                                Copy Link
                            </button>
                        </div>

                        <button
                            onClick={() => setShowShareModal(false)}
                            className="cursor-pointer w-full mt-4 py-2 text-muted-foreground hover:bg-muted rounded-lg transition-colors"
                        >
                            Close
                        </button>
                    </div>
                </div>
            )}
        </div>
    )
}
