package com.lox.admin.data.api

object ApiConstants {
    const val BASE_URL = "http://143.246.43.251/" // TODO: Replace with actual base URL
    
    object Headers {
        const val AUTHORIZATION = "Authorization"
        const val BEARER = "Bearer "
        const val CONTENT_TYPE = "Content-Type"
        const val ACCEPT = "Accept"
        const val APPLICATION_JSON = "application/json"
        const val ACCEPT_LANGUAGE = "Accept-Language"
        const val ARABIC = "ar"
    }
    
    object QueryParams {
        const val PAGE = "page"
        const val PER_PAGE = "per_page"
        const val SEARCH = "search"
        const val SORT = "sort"
        const val ORDER = "order"
        const val STATUS = "status"
        const val DATE_FROM = "date_from"
        const val DATE_TO = "date_to"
        const val AGENT_ID = "agent_id"
        const val COUNTRY = "country"
        const val OPERATOR = "operator"
    }
    
    object Endpoints {
        // Auth
        const val LOGIN = "api/login"
        const val LOGOUT = "api/logout"
        const val REFRESH_TOKEN = "api/refresh-token"
        const val CHANGE_PASSWORD = "api/account/change-password"
        const val TOKENS = "api/tokens"
        const val TOKENS_ID = "api/tokens/"
        
        // Agents
        const val AGENTS = "api/agents"
        const val AGENTS_ID = "api/agents/"
        const val AGENT_BALANCES = "api/agent-balances"
        const val AGENT_BALANCES_ID = "api/agent-balances/"
        
        // Numbers
        const val NUMBERS = "api/numbers"
        const val NUMBERS_ID = "api/numbers/"
        const val NUMBERS_ALL = "api/numbers/all"
        const val NUMBERS_ALLOCATION_HISTORY = "api/numbers/allocation-history"
        const val NUMBERS_BLACKLIST = "api/numbers/blacklist"
        const val NUMBERS_BLACKLIST_ID = "api/numbers/blacklist/"
        const val NUMBERS_BULK_ALLOCATE = "api/numbers/bulk-allocate"
        const val NUMBERS_BULK_ASSIGN = "api/numbers/bulk-assign-many"
        const val NUMBERS_BULK_DELETE = "api/numbers/bulk-delete-many"
        const val NUMBERS_BULK_RANGE_IMPORT = "api/numbers/bulk-range-import"
        const val NUMBERS_BULK_UNASSIGN = "api/numbers/bulk-unassign-many"
        const val NUMBERS_DOWNLOAD = "api/numbers/download"
        const val NUMBERS_IMPORT_RANGE = "api/numbers/import-to-range"
        const val NUMBERS_RATE_CARD = "api/numbers/rate-card"
        const val NUMBERS_REVOKE = "api/numbers/revoke"
        const val NUMBERS_SMS_RANGES = "api/numbers/sms-ranges"
        const val NUMBERS_SMS_RANGES_ID = "api/numbers/sms-ranges/"
        const val NUMBERS_TEST = "api/numbers/test"
        const val NUMBERS_UPLOAD = "api/numbers/upload"
        
        // SMS
        const val SMS_DAILY_STATS = "api/sms/daily-stats"
        const val SMS_INBOUND = "api/sms/inbound"
        const val SMS_LOGS = "api/sms/logs"
        const val SMS_STATS = "api/sms/stats"
        const val SMS_TEST_LOGS = "api/sms/test-logs"
        const val SMS_TEST_NUMBERS = "api/sms/test-numbers"
        const val SMS_TEST_NUMBERS_ID = "api/sms/test-numbers/"
        const val SMS_TEST_NUMBERS_BULK = "api/sms/test-numbers/bulk"
        const val SMS_TEST_STATS = "api/sms/test-stats"
        
        // SMPP
        const val SMPP_ACCOUNTS = "api/smpp/accounts"
        const val SMPP_ACCOUNTS_ID = "api/smpp/accounts/"
        const val SMPP_CONNECTION_LOGS = "api/smpp/connection-logs"
        const val SMPP_DLR = "api/smpp/dlr"
        const val SMPP_SERVER_INFO = "api/smpp/server-info"
        const val SMPP_SESSIONS = "api/smpp/sessions"
        const val SMPP_SESSIONS_ID = "api/smpp/sessions/"
        const val SMPP_THROUGHPUT = "api/smpp/throughput"
        
        // Firewall
        const val FIREWALL_BLOCK_IP = "api/firewall/block-ip"
        const val FIREWALL_BLOCKED_IPS = "api/firewall/blocked-ips"
        const val FIREWALL_BLOCKED_IPS_ID = "api/firewall/blocked-ips/"
        const val FIREWALL_EVENTS = "api/firewall/events"
        const val FIREWALL_STATS = "api/firewall/stats"
        
        // Reports
        const val REPORTS_BUSINESS = "api/reports/business"
        const val SEARCH = "api/search"
        
        // Services & Settings
        const val SERVICES = "api/services"
        const val SETTINGS = "api/settings"
        
        // Payouts
        const val PAYOUT_RATES = "api/payout-rates"
        const val PAYOUT_REQUESTS = "api/payout-requests"
        const val PAYOUT_REQUESTS_ID = "api/payout-requests/"
        
        // Rate Limits
        const val RATE_LIMITS = "api/rate-limits"
        
        // Registration Requests
        const val REGISTRATION_REQUESTS = "api/registration-requests"
        const val REGISTRATION_REQUESTS_ID = "api/registration-requests/"
        
        // Users & Clients
        const val USERS = "api/users"
        const val USERS_ID = "api/users/"
        const val CLIENTS = "api/clients"
        const val CLIENTS_ID = "api/clients/"
        const val HIERARCHY = "api/hierarchy"
        const val HTTP_AGENTS = "api/http-agents"
        const val LOGIN_ACTIVITY = "api/login-activity"
        const val AUDIT_LOGS = "api/audit-logs"
        const val ANNOUNCEMENTS = "api/announcements"
        const val ANNOUNCEMENTS_ID = "api/announcements/"
        const val AUTO_RECLAIM = "api/auto-reclaim"
        const val AUTO_RECLAIM_RUN = "api/auto-reclaim/run"
        const val BACKUP_EXPORT = "api/backup/export"
        const val BACKUP_RESTORE = "api/backup/restore"
        const val CLI_ROUTES = "api/cli-routes"
        const val CLI_ROUTES_ID = "api/cli-routes/"
        const val CR_API_CONNECTIONS = "api/cr-api-connections"
        const val CR_API_CONNECTIONS_ID = "api/cr-api-connections/"
        const val DASHBOARD_STATS = "api/dashboard/stats"
        const val NUMBER_TRANSFERS = "api/number-transfers"
        const val SUPPORT_TICKETS = "api/support-tickets"
        const val TESTPANEL_ACCOUNTS = "api/testpanel-accounts"
        const val TESTPANEL_ACCOUNTS_ID = "api/testpanel-accounts/"
    }
}