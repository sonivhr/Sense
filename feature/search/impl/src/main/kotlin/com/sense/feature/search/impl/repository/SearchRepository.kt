package com.sense.feature.search.impl.repository

import javax.inject.Singleton
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface SearchRepository {
    suspend fun search(query: String): List<Feature>
}

@Singleton
class FakeSearchRepository @Inject constructor(
    private val embeddingModel: FeatureEmbeddingModel,
) : SearchRepository {

    override suspend fun search(
        query: String,
    ): List<Feature> = withContext(Dispatchers.Default) {
        val queryEmbedding = embeddingModel.encode(query)
        rankFeaturesBySimilarity(
            featureEmbeddings = featureEmbeddings,
            query = query,
            queryEmbedding = queryEmbedding,
        )
    }

    private val featureEmbeddings: List<FeatureEmbeddings> by lazy {
        features.map { feature ->
            FeatureEmbeddings(
                feature = feature,
                titleEmbedding = embeddingModel.encode(feature.title),
                descriptionEmbedding = embeddingModel.encode(feature.description),
                intentEmbeddings = feature.intents.map { intent ->
                    intent to embeddingModel.encode(intent)
                },
            )
        }
    }

    private val features = listOf(
        Feature(
            category = "Core Banking Features",
            title = "Account balance",
            description = "View balances for savings, current, salary, and joint accounts.",
            intents = listOf(
                "check balance",
                "how much money do i have",
                "account balance",
                "available funds",
                "remaining balance",
                "money in my account",
                "current balance",
                "bank balance",
                "cash available",
                "see account amount"
            )
        ),
        Feature(
            category = "Core Banking Features",
            title = "Transaction history",
            description = "Filterable list of recent and past transactions.",
            intents = listOf(
                "recent transactions",
                "payment history",
                "past transactions",
                "statement of transactions",
                "where did my money go",
                "last payments",
                "transaction details",
                "money spent",
                "completed transactions",
                "account activity"
            )
        ),
        Feature(
            category = "Core Banking Features",
            title = "Money transfer",
            description = "Send money via bank transfer, UPI, Faster Payments, or internal transfers.",
            intents = listOf(
                "send money",
                "transfer money",
                "pay someone",
                "move funds",
                "bank transfer",
                "send funds",
                "make payment",
                "wire transfer",
                "move money",
                "transfer to another account"
            )
        ),
        Feature(
            category = "Core Banking Features",
            title = "Add beneficiary",
            description = "Manage saved payees for quick transfers.",
            intents = listOf(
                "add payee",
                "new beneficiary",
                "save recipient",
                "add account to transfer",
                "manage payees",
                "create beneficiary",
                "add transfer recipient",
                "set up payee",
                "new transfer contact",
                "beneficiary management"
            )
        ),
        Feature(
            category = "Core Banking Features",
            title = "Scheduled payments",
            description = "Standing orders, recurring transfers, auto-pay setups.",
            intents = listOf(
                "automatic payments",
                "setup recurring payment",
                "standing order",
                "monthly payments",
                "auto pay",
                "repeat payment",
                "future payment schedule",
                "scheduled transfer",
                "regular payments",
                "payment automation"
            )
        ),
        Feature(
            category = "Core Banking Features",
            title = "Upcoming payments",
            description = "Bills, EMIs, subscriptions, direct debits due soon.",
            intents = listOf(
                "future bills",
                "payments due soon",
                "upcoming subscriptions",
                "what do I need to pay next",
                "pending payments",
                "next bills",
                "future payments",
                "due payments",
                "upcoming direct debits",
                "things I need to pay"
            )
        ),
        Feature(
            category = "Core Banking Features",
            title = "Bill payments",
            description = "Electricity, water, broadband, credit card bills, etc.",
            intents = listOf(
                "pay electricity bill",
                "pay utility bill",
                "settle bill",
                "pay broadband",
                "pay water bill",
                "pay credit card bill",
                "bill payment",
                "pay gas bill",
                "make bill payment",
                "utilities payment"
            )
        ),
        Feature(
            category = "Core Banking Features",
            title = "Card management",
            description = "Freeze/unfreeze card, change PIN, set limits, replace card.",
            intents = listOf(
                "freeze card",
                "block card",
                "lost my card",
                "change card pin",
                "replace card",
                "unfreeze card",
                "manage card",
                "set spending limits",
                "disable card",
                "card settings"
            )
        ),
        Feature(
            category = "Security & Profile",
            title = "Login & authentication",
            description = "Biometrics, passcodes, device binding.",
            intents = listOf(
                "login problem",
                "authentication",
                "face id",
                "fingerprint login",
                "secure sign in",
                "account login",
                "unlock account",
                "verify identity",
                "biometric login",
                "passcode settings"
            )
        ),
        Feature(
            category = "Security & Profile",
            title = "Notifications",
            description = "Alerts for transactions, low balance, suspicious activity.",
            intents = listOf(
                "payment alerts",
                "transaction notifications",
                "bank alerts",
                "low balance warning",
                "security notifications",
                "push notifications",
                "alert preferences",
                "account alerts",
                "money alerts",
                "notification settings"
            )
        ),
        Feature(
            category = "Security & Profile",
            title = "KYC update",
            description = "Document upload, verification status.",
            intents = listOf(
                "update kyc",
                "verify identity",
                "upload documents",
                "identity verification",
                "kyc status",
                "complete verification",
                "proof of address",
                "update personal documents",
                "know your customer",
                "customer verification"
            )
        ),
        Feature(
            category = "Security & Profile",
            title = "Profile settings",
            description = "Personal details, communication preferences.",
            intents = listOf(
                "edit profile",
                "change address",
                "update phone number",
                "change email",
                "personal information",
                "profile details",
                "account settings",
                "preferences",
                "manage profile",
                "user settings"
            )
        ),
        Feature(
            category = "Cards & Payments",
            title = "Credit card dashboard",
            description = "Outstanding amount, statement, rewards.",
            intents = listOf(
                "credit card overview",
                "card balance",
                "credit card status",
                "outstanding amount",
                "card summary",
                "credit card details",
                "view statement",
                "credit usage",
                "card account",
                "credit information"
            )
        ),
        Feature(
            category = "Cards & Payments",
            title = "Credit card payment",
            description = "Pay dues, set auto-pay.",
            intents = listOf(
                "pay credit card",
                "clear card dues",
                "credit card bill",
                "card payment",
                "settle credit card",
                "pay outstanding balance",
                "make card payment",
                "card due payment",
                "repay credit card",
                "credit payment"
            )
        ),
        Feature(
            category = "Cards & Payments",
            title = "Rewards & cashback",
            description = "Points, redemption, offers.",
            intents = listOf(
                "reward points",
                "cashback",
                "redeem rewards",
                "offers",
                "benefits",
                "loyalty points",
                "bonus rewards",
                "cashback offers",
                "redeem points",
                "bank rewards"
            )
        ),
        Feature(
            category = "Savings & Investments",
            title = "Fixed deposits",
            description = "Create, break, renew FD.",
            intents = listOf(
                "open fd",
                "fixed deposit",
                "invest money safely",
                "deposit investment",
                "renew fd",
                "break fd",
                "fixed savings",
                "term deposit",
                "fd account",
                "create deposit"
            )
        ),
        Feature(
            category = "Savings & Investments",
            title = "Recurring deposits",
            description = "Monthly savings plans.",
            intents = listOf(
                "monthly savings",
                "rd account",
                "recurring deposit",
                "save every month",
                "automatic savings",
                "investment plan",
                "monthly deposit",
                "start rd",
                "deposit every month",
                "regular savings"
            )
        ),
        Feature(
            category = "Savings & Investments",
            title = "Mutual funds",
            description = "SIP, lumpsum, portfolio view.",
            intents = listOf(
                "sip investment",
                "invest in funds",
                "mutual fund portfolio",
                "fund investments",
                "lumpsum investment",
                "start sip",
                "wealth growth",
                "investment funds",
                "equity funds",
                "fund holdings"
            )
        ),
        Feature(
            category = "Savings & Investments",
            title = "Goal-based savings",
            description = "Buckets for travel, emergency fund, etc.",
            intents = listOf(
                "save for vacation",
                "travel savings",
                "emergency fund",
                "savings goals",
                "goal planning",
                "save for house",
                "future savings",
                "money goals",
                "saving targets",
                "goal account"
            )
        ),
        Feature(
            category = "Statements & Documents",
            title = "Download statements",
            description = "Monthly, quarterly, yearly.",
            intents = listOf(
                "bank statement",
                "download statement",
                "account statement",
                "monthly statement",
                "transaction report",
                "pdf statement",
                "statement download",
                "account report",
                "banking records",
                "statement history"
            )
        ),
        Feature(
            category = "Statements & Documents",
            title = "Tax documents",
            description = "Form 16A, interest certificates.",
            intents = listOf(
                "tax forms",
                "interest certificate",
                "tax statement",
                "tax documents",
                "income proof",
                "tax records",
                "financial certificate",
                "tax reporting",
                "form 16",
                "tax information"
            )
        ),
        Feature(
            category = "Support & Utility",
            title = "ATM locator",
            description = "Nearby ATMs and branches.",
            intents = listOf(
                "find atm",
                "nearby atm",
                "nearest branch",
                "cash withdrawal",
                "bank locations",
                "atm near me",
                "closest atm",
                "bank branch",
                "where can i withdraw cash",
                "atm search"
            )
        ),
        Feature(
            category = "Support & Utility",
            title = "Customer support",
            description = "Chat, call, FAQs.",
            intents = listOf(
                "help",
                "contact bank",
                "customer service",
                "chat support",
                "call support",
                "talk to agent",
                "need assistance",
                "support team",
                "bank help",
                "resolve issue"
            )
        ),
        Feature(
            category = "Support & Utility",
            title = "Service requests",
            description = "Chequebook request, dispute transaction, update address.",
            intents = listOf(
                "request chequebook",
                "dispute transaction",
                "service request",
                "raise request",
                "update address",
                "bank service",
                "request support action",
                "account maintenance",
                "submit request",
                "banking request"
            )
        ),
    )
}
