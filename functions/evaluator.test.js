
const test = require("node:test");
const assert = require("node:assert/strict");

const {
    validateSubmission,
    buildPrompt,
    parseFeedback,
    evaluateCode
} = require("./evaluator");

const sampleQuestion = "Reverse a string in Java.";

const sampleCode = `
public String reverse(String input) {
    return new StringBuilder(input).reverse().toString();
}
`;

const sampleFeedback = {
    logic: "The reversal approach appears correct.",
    timeComplexity: "O(n) time complexity.",
    spaceComplexity: "O(n) auxiliary space.",
    edgeCases: "Consider null and empty strings.",
    readability: "The solution is clear and concise.",
    recommendations: "Add null input validation."
};

test("Accepts a valid submission", () => {
    assert.doesNotThrow(() => {
        validateSubmission(sampleQuestion, sampleCode);
    });
});

test("Rejects an empty question", () => {
    assert.throws(() => {
        validateSubmission("", sampleCode);
    });
});

test("Rejects empty source code", () => {
    assert.throws(() => {
        validateSubmission(sampleQuestion, "");
    });
});

test("Rejects whitespace-only source code", () => {
    assert.throws(() => {
        validateSubmission(sampleQuestion, "   ");
    });
});

test("Rejects a null question", () => {
    assert.throws(() => {
        validateSubmission(null, sampleCode);
    });
});

test("Rejects non-string source code", () => {
    assert.throws(() => {
        validateSubmission(sampleQuestion, 12345);
    });
});

test("Rejects excessively long questions", () => {
    assert.throws(() => {
        validateSubmission("a".repeat(10001), sampleCode);
    });
});

test("Rejects excessively long source code", () => {
    assert.throws(() => {
        validateSubmission(
            sampleQuestion,
            "a".repeat(20001)
        );
    });
});

test("Prompt includes all evaluation criteria", () => {
    const prompt = buildPrompt().toLowerCase();

    assert.ok(prompt.includes("logic"));
    assert.ok(prompt.includes("time complexity"));
    assert.ok(prompt.includes("space complexity"));
    assert.ok(prompt.includes("edge cases"));
    assert.ok(prompt.includes("readability"));
    assert.ok(prompt.includes("recommendations"));
});

test("Parses valid AI feedback", () => {
    const result = parseFeedback(
        JSON.stringify(sampleFeedback)
    );

    assert.deepEqual(result, sampleFeedback);
});

test("Rejects malformed JSON", () => {
    assert.throws(() => {
        parseFeedback("Invalid JSON");
    });
});

test("Rejects missing feedback fields", () => {
    assert.throws(() => {
        parseFeedback(JSON.stringify({
            logic: "Correct"
        }));
    });
});

test("Rejects empty AI output", () => {
    assert.throws(() => {
        parseFeedback("");
    });
});

test("Rejects incorrect feedback data types", () => {
    assert.throws(() => {
        parseFeedback(JSON.stringify({
            ...sampleFeedback,
            logic: 100
        }));
    });
});

test("Evaluates code using a mock OpenAI client", async () => {
    const mockClient = {
        responses: {
            create: async (request) => {
                assert.equal(request.model, "gpt-4.1-mini");
                assert.equal(request.text.format.strict, true);

                const input = JSON.parse(request.input);
                assert.equal(input.question, sampleQuestion);
                assert.equal(input.sourceCode, sampleCode);

                return {
                    status: "completed",
                    output_text: JSON.stringify(sampleFeedback)
                };
            }
        }
    };

    const result = await evaluateCode(
        mockClient,
        sampleQuestion,
        sampleCode
    );

    assert.deepEqual(result, sampleFeedback);
});

test("Handles incomplete AI responses", async () => {
    const mockClient = {
        responses: {
            create: async () => ({
                status: "incomplete",
                output_text: ""
            })
        }
    };

    await assert.rejects(() =>
        evaluateCode(
            mockClient,
            sampleQuestion,
            sampleCode
        )
    );
});

test("Handles OpenAI API failures", async () => {
    const mockClient = {
        responses: {
            create: async () => {
                throw new Error("API unavailable");
            }
        }
    };

    await assert.rejects(
        () => evaluateCode(
            mockClient,
            sampleQuestion,
            sampleCode
        ),
        /API unavailable/
    );
});
