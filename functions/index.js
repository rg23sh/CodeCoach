
const { onCall, HttpsError } =
    require("firebase-functions/v2/https");

const { defineSecret } =
    require("firebase-functions/params");

const OpenAI = require("openai");

const {
    validateSubmission,
    evaluateCode
} = require("./evaluator");

// API key stored securely in Firebase.
const openaiApiKey = defineSecret("OPENAI_API_KEY");

// Firebase callable function for Android.
exports.analyzeCode = onCall(
    {
        secrets: [openaiApiKey],
        region: "us-central1",
        timeoutSeconds: 120,
        memory: "256MiB",
        maxInstances: 3
    },
    async (request) => {

        // Only authenticated users may submit code.
        if (!request.auth) {
            throw new HttpsError(
                "unauthenticated",
                "Please log in before submitting code."
            );
        }

        const { question, sourceCode } = request.data || {};

        // Validate the submitted information.
        try {
            validateSubmission(question, sourceCode);
        } catch (error) {
            throw new HttpsError(
                "invalid-argument",
                error.message
            );
        }

        try {
            const client = new OpenAI({
                apiKey: openaiApiKey.value(),
                timeout: 60000,
                maxRetries: 1
            });

            const feedback = await evaluateCode(
                client,
                question,
                sourceCode
            );

            return {
                success: true,
                feedback: feedback
            };

        } catch (error) {
            console.error(
                "Code evaluation failed:",
                error.name,
                error.status || ""
            );

            if (error.status === 429) {
                throw new HttpsError(
                    "resource-exhausted",
                    "AI service is busy or its quota has been reached."
                );
            }

            throw new HttpsError(
                "internal",
                "Unable to analyze the code. Please try again."
            );
        }
    }
);
