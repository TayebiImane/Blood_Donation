
export default function DashboardLayout({ children }: { children: React.ReactNode }) {
    return (
        <div className="flex-1 bg-secondary/20 py-12">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                {children}
            </div>
        </div>
    )
}