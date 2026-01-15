
export default function MessagesPage() {
    return (
        <div className="bg-white rounded-2xl h-full shadow-lg border border-border p-12 flex flex-col items-center justify-center text-center">
            <div className="w-16 h-16 rounded-full border bg-secondary/30 flex items-center justify-center mx-auto mb-4">
                <svg
                    className="w-8 h-8 text-muted-foreground"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                >
                    <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        strokeWidth={2}
                        d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"
                    />
                </svg>
            </div>
            <h3 className="text-xl font-semibold text-foreground mb-2">Select a Conversation</h3>
        </div>
    )
}
