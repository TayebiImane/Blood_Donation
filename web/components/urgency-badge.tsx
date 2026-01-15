import { Badge } from "@/components/ui/badge"

interface UrgencyBadgeProps {
    level: "LOW" | "MEDIUM" | "CRITICAL"
}

const urgencyConfig = {
    low: { label: "Low Priority", color: "bg-blue-100 text-blue-700 border-blue-300" },
    medium: { label: "Medium Priority", color: "bg-yellow-100 text-yellow-700 border-yellow-300" },
    critical: { label: "Critical", color: "bg-red-100 text-red-700 border-red-300" },
}

export function UrgencyBadge({ level }: UrgencyBadgeProps) {
    const config = urgencyConfig[level.toLowerCase() as keyof typeof urgencyConfig];
    return (
        <Badge className={config.color} variant="outline">
            {config.label}
        </Badge>
    )
}
