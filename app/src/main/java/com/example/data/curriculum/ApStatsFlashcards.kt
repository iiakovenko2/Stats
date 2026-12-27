package com.example.data.curriculum

import com.example.data.model.FlashcardItem
import com.example.data.model.FlashcardType

object ApStatsFlashcards {

    val builtInCards: List<FlashcardItem> = listOf(
        // UNIT 1: Exploring One-Variable Data
        FlashcardItem(
            id = "u1_c01",
            unitId = "unit_1",
            type = FlashcardType.FORMULA,
            frontTitle = "Standardized Score (z-score)",
            frontPrompt = "How do you standardize an observation x from a distribution with mean μ and standard deviation σ?",
            formula = "z = (x − μ) / σ",
            backAnswer = "A z-score measures how many standard deviations an observation falls above (positive) or below (negative) the mean.",
            examTip = "Always interpret z-scores in context with direction: '1.4 standard deviations ABOVE the mean quiz score'."
        ),
        FlashcardItem(
            id = "u1_c02",
            unitId = "unit_1",
            type = FlashcardType.FORMULA,
            frontTitle = "1.5 × IQR Outlier Rule",
            frontPrompt = "What are the lower and upper fences for identifying outliers using quartiles?",
            formula = "Low < Q₁ − 1.5·IQR  |  High > Q₃ + 1.5·IQR",
            backAnswer = "Where IQR = Q₃ − Q₁. Any observation strictly below the lower fence or above the upper fence is flagged as an outlier.",
            examTip = "Show both fence calculations on FRQs even when an outlier looks obvious on a graph."
        ),
        FlashcardItem(
            id = "u1_c03",
            unitId = "unit_1",
            type = FlashcardType.CONCEPT,
            frontTitle = "Empirical Rule (68–95–99.7)",
            frontPrompt = "In an approximately Normal distribution, what percentage of data lies within 1, 2, and 3 standard deviations of μ?",
            formula = "μ ± 1σ → 68%  |  μ ± 2σ → 95%  |  μ ± 3σ → 99.7%",
            backAnswer = "Approximately 68% of observations lie within 1 SD, 95% within 2 SDs, and 99.7% within 3 SDs of the mean.",
            examTip = "Great for quick MCQ sanity checks, though normalcdf gives higher precision on free response."
        ),
        FlashcardItem(
            id = "u1_c04",
            unitId = "unit_1",
            type = FlashcardType.DEFINITION,
            frontTitle = "Resistant Measures",
            frontPrompt = "Which measures of center and spread are resistant to extreme outliers and skewness?",
            formula = "Resistant: Median & IQR  |  Non-resistant: Mean & SD",
            backAnswer = "A statistic is resistant if extreme values or skewness have little effect on it. Report Median & IQR for skewed distributions.",
            examTip = "When asked why mean > median, cite right skewness pulling the non-resistant mean toward the upper tail."
        ),
        FlashcardItem(
            id = "u1_c05",
            unitId = "unit_1",
            type = FlashcardType.FORMULA,
            frontTitle = "Linear Transformation of Data",
            frontPrompt = "If every value x is transformed to y = a + b·x, how do center and spread change?",
            formula = "ȳ = a + b·x̄   |   sᵧ = |b|·sₓ   |   IQRᵧ = |b|·IQRₓ",
            backAnswer = "Adding a constant a shifts center and position measures by a, leaving spread unchanged. Multiplying by b scales BOTH center and spread by |b|.",
            examTip = "Shape never changes under a positive linear transformation (negative b reverses skewness)."
        ),
        FlashcardItem(
            id = "u1_c06",
            unitId = "unit_1",
            type = FlashcardType.CALCULATOR,
            frontTitle = "TI-84 Normal Probability & Inverse",
            frontPrompt = "Which calculator commands find Normal tail probabilities and percentiles?",
            formula = "normalcdf(lower, upper, μ, σ)  |  invNorm(areaLeft, μ, σ)",
            backAnswer = "normalcdf computes area between lower and upper bounds; invNorm finds the cutoff x-value for a given cumulative area to the left.",
            examTip = "Never write bare calculator syntax on FRQs—always label μ, σ, and bounds or sketch a shaded Normal curve!"
        ),

        // UNIT 2: Exploring Two-Variable Data
        FlashcardItem(
            id = "u2_c01",
            unitId = "unit_2",
            type = FlashcardType.FORMULA,
            frontTitle = "Least-Squares Regression Line (LSRL)",
            frontPrompt = "How are the slope b and y-intercept a computed from summary statistics (x̄, sₓ, ȳ, sᵧ, r)?",
            formula = "ŷ = a + bx  |  b = r·(sᵧ / sₓ)  |  a = ȳ − b·x̄",
            backAnswer = "The LSRL minimizes the sum of squared vertical residuals Σ(y − ŷ)² and is guaranteed to pass through the mean point (x̄, ȳ).",
            examTip = "Always define x and y and put a hat on ŷ (or write 'predicted y')."
        ),
        FlashcardItem(
            id = "u2_c02",
            unitId = "unit_2",
            type = FlashcardType.FORMULA,
            frontTitle = "Residual Definition",
            frontPrompt = "What is the formula for a residual and what does a negative residual mean?",
            formula = "Residual = y − ŷ  (Actual − Predicted)",
            backAnswer = "A negative residual means the actual observed response y fell below the line's prediction ŷ (the model overpredicted).",
            examTip = "Remember AP = Actual minus Predicted! The sum of all LSRL residuals is always 0."
        ),
        FlashcardItem(
            id = "u2_c03",
            unitId = "unit_2",
            type = FlashcardType.DEFINITION,
            frontTitle = "Coefficient of Determination (R²)",
            frontPrompt = "How do you interpret R² = 0.76 in context on an AP Statistics FRQ?",
            formula = "R² = r² = 1 − (Σ(y − ŷ)² / Σ(y − ȳ)²)",
            backAnswer = "About 76% of the variability in [response y] is explained by the linear relationship with [explanatory x].",
            examTip = "Memorize the exact rubric template: 'About [R²]% of the variation in [y] is accounted for by the LSRL with [x].'"
        ),
        FlashcardItem(
            id = "u2_c04",
            unitId = "unit_2",
            type = FlashcardType.DEFINITION,
            frontTitle = "Residual Standard Deviation (s)",
            frontPrompt = "What does the standard deviation of the residuals s measure?",
            formula = "s = √[ Σ(y − ŷ)² / (n − 2) ]",
            backAnswer = "s measures the typical distance between actual y-values and predicted ŷ-values when using the LSRL.",
            examTip = "Unlike R², s has the same units as the response variable y."
        ),
        FlashcardItem(
            id = "u2_c05",
            unitId = "unit_2",
            type = FlashcardType.CONCEPT,
            frontTitle = "High-Leverage vs. Influential Point",
            frontPrompt = "How does a high-leverage point differ from a regression outlier?",
            formula = "Extreme x → High Leverage  |  Large |y − ŷ| → Outlier",
            backAnswer = "A point with an extreme x-value has high leverage and can strongly pull the slope b. A point is influential if removing it substantially changes slope, intercept, or r.",
            examTip = "A high-leverage point that lies right on the existing line strengthens r without changing the slope!"
        ),

        // UNIT 3: Collecting Data
        FlashcardItem(
            id = "u3_c01",
            unitId = "unit_3",
            type = FlashcardType.DEFINITION,
            frontTitle = "Stratified vs. Cluster Sampling",
            frontPrompt = "What is the key difference between stratified random sampling and cluster sampling?",
            formula = "Stratified: SOME from ALL  |  Cluster: ALL from SOME",
            backAnswer = "Stratified divides into homogeneous groups and takes an SRS from every stratum. Cluster divides into mixed groups, picks a few clusters at random, and surveys everyone inside them.",
            examTip = "On FRQs, justify stratification by explaining how it guarantees representation and reduces sampling variability."
        ),
        FlashcardItem(
            id = "u3_c02",
            unitId = "unit_3",
            type = FlashcardType.CONCEPT,
            frontTitle = "Scope of Inference",
            frontPrompt = "When can you generalize to a population, and when can you claim cause-and-effect?",
            formula = "Random Selection → Generalize  |  Random Assignment → Causation",
            backAnswer = "Random selection from the population allows generalizing results. Random assignment of subjects to treatments balances confounding variables and allows causal claims.",
            examTip = "Volunteers randomly assigned to treatments allow causal inference ONLY for people similar to the volunteers."
        ),
        FlashcardItem(
            id = "u3_c03",
            unitId = "unit_3",
            type = FlashcardType.DEFINITION,
            frontTitle = "Confounding Variable",
            frontPrompt = "What defines a confounding variable in an observational study or experiment?",
            backAnswer = "A variable associated with BOTH the explanatory variable (treatment) AND the response variable, making it impossible to separate its effect from the explanatory variable's effect.",
            examTip = "To earn full credit, explicitly link the confounding variable to BOTH x and y in context."
        ),
        FlashcardItem(
            id = "u3_c04",
            unitId = "unit_3",
            type = FlashcardType.CONCEPT,
            frontTitle = "Randomized Block Design",
            frontPrompt = "Why and how do researchers use blocking in an experiment?",
            formula = "Group by blocking trait → Randomly assign treatments inside each block",
            backAnswer = "Blocking separates experimental units into homogeneous groups based on a variable known to affect the response, reducing unexplained variability so treatment differences stand out.",
            examTip = "Never say 'randomly assign subjects into blocks'—blocks are formed by existing traits like age or experience."
        ),
        FlashcardItem(
            id = "u3_c05",
            unitId = "unit_3",
            type = FlashcardType.DEFINITION,
            frontTitle = "Types of Sampling Bias",
            frontPrompt = "Distinguish undercoverage, nonresponse, and response bias.",
            backAnswer = "Undercoverage leaves parts of the population out of the sampling frame. Nonresponse occurs when selected individuals cannot be reached or refuse. Response bias happens when question wording or interviewer presence skews answers.",
            examTip = "Always state the likely direction of bias (overestimate or underestimate) on FRQs."
        ),

        // UNIT 4: Probability & Random Variables
        FlashcardItem(
            id = "u4_c01",
            unitId = "unit_4",
            type = FlashcardType.FORMULA,
            frontTitle = "General Addition & Conditional Rules",
            frontPrompt = "State the General Addition Rule and Conditional Probability formula.",
            formula = "P(A ∪ B) = P(A) + P(B) − P(A ∩ B)\nP(A | B) = P(A ∩ B) / P(B)",
            backAnswer = "Subtract P(A ∩ B) so overlapping outcomes aren't counted twice. Conditional probability restricts the sample space to event B.",
            examTip = "Use a two-way table or tree diagram whenever conditional probabilities are given in word problems."
        ),
        FlashcardItem(
            id = "u4_c02",
            unitId = "unit_4",
            type = FlashcardType.CONCEPT,
            frontTitle = "Testing Independence of Events",
            frontPrompt = "How do you prove mathematically that events A and B are independent?",
            formula = "P(A | B) = P(A)   or   P(A ∩ B) = P(A) · P(B)",
            backAnswer = "Events are independent if knowing B occurred does not change the probability of A. Show the exact numbers on both sides to justify!",
            examTip = "Mutually exclusive events with nonzero probabilities are NEVER independent because P(A | B) = 0 ≠ P(A)."
        ),
        FlashcardItem(
            id = "u4_c03",
            unitId = "unit_4",
            type = FlashcardType.FORMULA,
            frontTitle = "Discrete Random Variable Mean & SD",
            frontPrompt = "How do you find the expected value μₓ and standard deviation σₓ of a discrete random variable X?",
            formula = "μₓ = Σ xᵢ·pᵢ  |  σₓ = √[ Σ (xᵢ − μₓ)²·pᵢ ]",
            backAnswer = "Expected value is the probability-weighted long-run average of X. Standard deviation measures typical distance of outcomes from μₓ.",
            examTip = "μₓ does NOT have to be a possible outcome of X (e.g., 2.35 children); never round expected value to an integer!"
        ),
        FlashcardItem(
            id = "u4_c04",
            unitId = "unit_4",
            type = FlashcardType.FORMULA,
            frontTitle = "Combining Independent Random Variables",
            frontPrompt = "For independent X and Y, what are the mean and SD of (X − Y)?",
            formula = "μ_(X − Y) = μₓ − μᵧ  |  σ_(X − Y) = √(σₓ² + σᵧ²)",
            backAnswer = "Means subtract directly, but VARIANCES ALWAYS ADD—even when finding a difference—because subtracting independent variables still increases uncertainty!",
            examTip = "Watch out for 2X vs X₁ + X₂: Var(2X) = 4·Var(X), whereas Var(X₁ + X₂) = 2·Var(X)."
        ),
        FlashcardItem(
            id = "u4_c05",
            unitId = "unit_4",
            type = FlashcardType.FORMULA,
            frontTitle = "Binomial Distribution (BINS)",
            frontPrompt = "State the BINS conditions, probability formula, mean, and SD of a Binomial RV.",
            formula = "P(X = k) = C(n,k)·pᵏ(1−p)ⁿ⁻ᵏ\nμₓ = n·p  |  σₓ = √[n·p·(1−p)]",
            backAnswer = "BINS: Binary outcomes, Independent trials, fixed Number of trials n, Same probability p of success on each trial.",
            examTip = "On calculator: binompdf(n, p, k) for P(X = k); binomcdf(n, p, k) for P(X ≤ k)."
        ),
        FlashcardItem(
            id = "u4_c06",
            unitId = "unit_4",
            type = FlashcardType.FORMULA,
            frontTitle = "Geometric Distribution (BITS)",
            frontPrompt = "When is a random variable Geometric, and what are its probability, mean, and SD?",
            formula = "P(X = k) = (1 − p)ᵏ⁻¹ · p\nμₓ = 1 / p  |  σₓ = √(1 − p) / p",
            backAnswer = "Counts the number of trials UNTIL the first success. BITS: Binary, Independent, Trials until first success (no fixed n), Same probability p.",
            examTip = "Geometric distributions are ALWAYS right-skewed with their peak at k = 1."
        ),

        // UNIT 5: Sampling Distributions
        FlashcardItem(
            id = "u5_c01",
            unitId = "unit_5",
            type = FlashcardType.FORMULA,
            frontTitle = "Sampling Distribution of p̂",
            frontPrompt = "What are the mean, standard deviation, and Normal condition for sample proportion p̂?",
            formula = "μ_p̂ = p  |  σ_p̂ = √[ p(1 − p) / n ]\nLarge Counts: np ≥ 10 and n(1 − p) ≥ 10",
            backAnswer = "p̂ is an unbiased estimator of p. The SD formula requires the 10% condition (n ≤ 0.10·N) when sampling without replacement.",
            examTip = "When asked about shape, you MUST show numerical verification of both np ≥ 10 and n(1−p) ≥ 10."
        ),
        FlashcardItem(
            id = "u5_c02",
            unitId = "unit_5",
            type = FlashcardType.FORMULA,
            frontTitle = "Sampling Distribution of x̄",
            frontPrompt = "What are the mean and standard deviation of the sample mean x̄?",
            formula = "μ_x̄ = μ  |  σ_x̄ = σ / √n",
            backAnswer = "The center equals the population mean μ, and spread shrinks by √n as sample size grows (assuming 10% condition when sampling without replacement).",
            examTip = "To cut the standard deviation of x̄ in half, you must QUADRUPLE the sample size (4n)."
        ),
        FlashcardItem(
            id = "u5_c03",
            unitId = "unit_5",
            type = FlashcardType.CONCEPT,
            frontTitle = "Central Limit Theorem (CLT)",
            frontPrompt = "What does the Central Limit Theorem guarantee for quantitative sample means?",
            formula = "n ≥ 30  ⇒  x̄ ~ Approx. N(μ, σ / √n)",
            backAnswer = "When drawing random samples of sufficiently large size (n ≥ 30) from ANY population distribution regardless of skewness, the sampling distribution of x̄ is approximately Normal.",
            examTip = "CLT applies to x̄ (quantitative means), NOT to p̂ (use Large Counts for p̂) and NOT to individual observations X."
        ),
        FlashcardItem(
            id = "u5_c04",
            unitId = "unit_5",
            type = FlashcardType.DEFINITION,
            frontTitle = "Bias vs. Variability of an Estimator",
            frontPrompt = "How do bias and variability differ on a dartboard analogy?",
            backAnswer = "Low bias means shots center around the bullseye (true parameter). Low variability means shots cluster tightly together. Increasing sample size reduces variability, NOT bias.",
            examTip = "Random sampling eliminates systematic bias; larger sample sizes reduce sampling variability."
        ),

        // UNIT 6: Inference for Proportions
        FlashcardItem(
            id = "u6_c01",
            unitId = "unit_6",
            type = FlashcardType.FORMULA,
            frontTitle = "1-Proportion z-Interval",
            frontPrompt = "Write the formula for a confidence interval estimating a single population proportion p.",
            formula = "p̂ ± z* · √[ p̂(1 − p̂) / n ]",
            backAnswer = "Conditions: Random sample, 10% condition, and Large Counts using sample counts (n·p̂ ≥ 10 and n(1−p̂) ≥ 10).",
            examTip = "Common z* values: 90% → 1.645, 95% → 1.960, 99% → 2.576."
        ),
        FlashcardItem(
            id = "u6_c02",
            unitId = "unit_6",
            type = FlashcardType.FORMULA,
            frontTitle = "1-Proportion z-Test Statistic",
            frontPrompt = "What is the test statistic for testing H₀: p = p₀?",
            formula = "z = (p̂ − p₀) / √[ p₀(1 − p₀) / n ]",
            backAnswer = "Uses the hypothesized null proportion p₀ in the standard deviation because we calculate the p-value assuming H₀ is true.",
            examTip = "Check Large Counts with p₀ (not p̂!) for a 1-prop z-test."
        ),
        FlashcardItem(
            id = "u6_c03",
            unitId = "unit_6",
            type = FlashcardType.FORMULA,
            frontTitle = "2-Proportion z-Test (Pooled)",
            frontPrompt = "When testing H₀: p₁ − p₂ = 0, how do you compute the pooled proportion p̂c and z-statistic?",
            formula = "p̂c = (x₁ + x₂) / (n₁ + n₂)\nz = (p̂₁ − p̂₂) / √[ p̂c(1−p̂c)(1/n₁ + 1/n₂) ]",
            backAnswer = "Because H₀ assumes p₁ = p₂, we pool both samples to estimate the shared proportion. Do NOT pool for a 2-prop confidence interval!",
            examTip = "Remember: Pool for 2-Prop z-TEST, never pool for 2-Prop z-INTERVAL."
        ),
        FlashcardItem(
            id = "u6_c04",
            unitId = "unit_6",
            type = FlashcardType.DEFINITION,
            frontTitle = "Interpreting a p-value",
            frontPrompt = "Write the AP-rubric interpretation of a p-value = 0.018.",
            backAnswer = "Assuming the null hypothesis H₀ is true, there is a 0.018 probability of observing a sample statistic this extreme or more extreme purely by chance.",
            examTip = "Never say a p-value is the 'probability that H₀ is true'—that is the #1 AP Stats misconception!"
        ),
        FlashcardItem(
            id = "u6_c05",
            unitId = "unit_6",
            type = FlashcardType.CONCEPT,
            frontTitle = "Type I Error, Type II Error & Power",
            frontPrompt = "Define Type I Error, Type II Error, and Power, and list ways to increase Power.",
            formula = "P(Type I) = α  |  P(Type II) = β  |  Power = 1 − β",
            backAnswer = "Type I: rejecting a true H₀. Type II: failing to reject a false H₀. Power: probability of correctly rejecting a false H₀. Increase Power by raising n, raising α, or having a true parameter farther from H₀.",
            examTip = "Increasing sample size n decreases BOTH Type II error β and standard error without raising α!"
        ),
        FlashcardItem(
            id = "u6_c06",
            unitId = "unit_6",
            type = FlashcardType.FORMULA,
            frontTitle = "Sample Size for Desired Margin of Error",
            frontPrompt = "How do you solve for the minimum sample size n to achieve margin of error ME for a proportion?",
            formula = "z* · √[ p*(1 − p*) / n ] ≤ ME\nn ≥ (z* / ME)² · p*(1 − p*)",
            backAnswer = "If no prior estimate p* is given, use conservative p* = 0.5 (maximizes p*(1−p*) = 0.25). Always round UP to the next whole integer!",
            examTip = "Even n = 384.16 must round UP to 385 to guarantee ME stays within the bound."
        ),

        // UNIT 7: Inference for Means
        FlashcardItem(
            id = "u7_c01",
            unitId = "unit_7",
            type = FlashcardType.FORMULA,
            frontTitle = "1-Sample t-Interval for μ",
            frontPrompt = "Write the confidence interval formula for a population mean μ when σ is unknown.",
            formula = "x̄ ± t* · (s / √n)   with df = n − 1",
            backAnswer = "Conditions: Random sample, 10% condition, and Normal/Large Sample (population Normal, n ≥ 30, or graph of sample has no strong skew/outliers).",
            examTip = "Always state the degrees of freedom df = n − 1 explicitly for full rubric credit."
        ),
        FlashcardItem(
            id = "u7_c02",
            unitId = "unit_7",
            type = FlashcardType.FORMULA,
            frontTitle = "1-Sample t-Test Statistic",
            frontPrompt = "How do you compute the t-test statistic for H₀: μ = μ₀?",
            formula = "t = (x̄ − μ₀) / (s / √n)   with df = n − 1",
            backAnswer = "Standardizes how many estimated standard errors the sample mean x̄ falls from the hypothesized mean μ₀.",
            examTip = "On calculator: Stat → Tests → T-Test; record t, df, and p-value clearly."
        ),
        FlashcardItem(
            id = "u7_c03",
            unitId = "unit_7",
            type = FlashcardType.CONCEPT,
            frontTitle = "Paired t vs. Two-Sample t",
            frontPrompt = "How do you decide between a paired t-procedure and a two-sample t-procedure?",
            formula = "Paired: 1 list of differences (μ_d)  |  2-Sample: 2 independent groups (μ₁ − μ₂)",
            backAnswer = "Use paired t when observations are linked (same subject measured twice, twins, matched pairs). Use 2-sample t only when the two samples are independent.",
            examTip = "Always specify subtraction order (e.g., μ_d = After − Before) when defining your parameter!"
        ),
        FlashcardItem(
            id = "u7_c04",
            unitId = "unit_7",
            type = FlashcardType.FORMULA,
            frontTitle = "2-Sample t-Test & Interval",
            frontPrompt = "What is the standard error for the difference of two independent sample means (x̄₁ − x̄₂)?",
            formula = "SE = √( s₁² / n₁ + s₂² / n₂ )\nCI: (x̄₁ − x̄₂) ± t* · SE",
            backAnswer = "On the AP exam, do NOT pool variances for 2-sample t-procedures—use Welch's unpooled df from the calculator (or conservative min(n₁−1, n₂−1)).",
            examTip = "Check the Normal/Large Sample condition SEPARATELY for BOTH groups!"
        ),
        FlashcardItem(
            id = "u7_c05",
            unitId = "unit_7",
            type = FlashcardType.CALCULATOR,
            frontTitle = "TI-84 t-Procedures & invT",
            frontPrompt = "Which TI-84 commands find t* critical values and t-test p-values?",
            formula = "invT(areaLeft, df)  |  tcdf(lower, upper, df)\nTests: T-Test, TInterval, 2-SampTTest",
            backAnswer = "For a 95% CI with df = 19, areaLeft = 0.975 → invT(0.975, 19) = 2.093. Always choose Pooled: No on 2-SampTTest.",
            examTip = "For a two-sided t-test, multiply the single-tail tcdf area by 2."
        ),

        // UNIT 8: Chi-Square Tests
        FlashcardItem(
            id = "u8_c01",
            unitId = "unit_8",
            type = FlashcardType.FORMULA,
            frontTitle = "Chi-Square Test Statistic",
            frontPrompt = "State the formula for the chi-square test statistic χ².",
            formula = "χ² = Σ [ (Observed − Expected)² / Expected ]",
            backAnswer = "Measures total squared relative discrepancy between observed counts and counts expected under H₀. Larger χ² values give smaller upper-tail p-values.",
            examTip = "Chi-square tests are ALWAYS right-tailed (upper tail only) and require raw COUNTS, never percentages!"
        ),
        FlashcardItem(
            id = "u8_c02",
            unitId = "unit_8",
            type = FlashcardType.FORMULA,
            frontTitle = "Expected Counts & Large Counts Condition",
            frontPrompt = "How are expected counts calculated in a two-way table, and what is the Large Counts condition?",
            formula = "Expected = (Row Total × Col Total) / Grand Total\nCondition: ALL Expected Counts ≥ 5",
            backAnswer = "Every cell's expected count must be at least 5 to ensure the test statistic follows an approximate χ² distribution.",
            examTip = "List ALL expected counts on your FRQ paper to prove you checked the condition!"
        ),
        FlashcardItem(
            id = "u8_c03",
            unitId = "unit_8",
            type = FlashcardType.CONCEPT,
            frontTitle = "Homogeneity vs. Independence",
            frontPrompt = "How do you distinguish a χ² Test for Homogeneity from a χ² Test for Independence?",
            formula = "Homogeneity: 2+ samples, 1 variable\nIndependence: 1 sample, 2 variables",
            backAnswer = "Both share the same math and df = (r−1)(c−1), but differ in study design and hypotheses. Homogeneity compares distributions across populations/treatments; Independence tests association between two variables in one population.",
            examTip = "Check how data were collected first: multiple samples/treatments → Homogeneity; single sample cross-classified → Independence."
        ),
        FlashcardItem(
            id = "u8_c04",
            unitId = "unit_8",
            type = FlashcardType.FORMULA,
            frontTitle = "Chi-Square Degrees of Freedom",
            frontPrompt = "What are the degrees of freedom formulas for Goodness of Fit vs. Two-Way χ² tests?",
            formula = "GOF: df = k − 1   |   Two-Way: df = (r − 1)(c − 1)",
            backAnswer = "k is the number of categories; r and c are the number of rows and columns (excluding totals). Sample size n does NOT affect χ² degrees of freedom!",
            examTip = "On TI-84: use χ²GOF-Test for 1-way lists and χ²-Test (Matrix [A]) for 2-way tables."
        ),

        // UNIT 9: Inference for Slopes
        FlashcardItem(
            id = "u9_c01",
            unitId = "unit_9",
            type = FlashcardType.FORMULA,
            frontTitle = "Linear Regression t-Interval & t-Test",
            frontPrompt = "State the confidence interval and test statistic for the true population slope β.",
            formula = "CI: b ± t* · SE_b   |   t = (b − β₀) / SE_b\ndf = n − 2",
            backAnswer = "Tests whether there is convincing evidence of a linear relationship between x and y (typically H₀: β = 0). Uses df = n − 2.",
            examTip = "Never confuse population slope β with Type II error β—state 'β = true slope of the population regression line relating [y] and [x]'."
        ),
        FlashcardItem(
            id = "u9_c02",
            unitId = "unit_9",
            type = FlashcardType.CONCEPT,
            frontTitle = "LINE Conditions for Slope Inference",
            frontPrompt = "What do each of the letters in LINE(R) stand for in regression inference?",
            formula = "Linear · Independent · Normal residuals · Equal SD · Random",
            backAnswer = "Linear form (no curve in residual plot), Independent observations (10% rule), Normal distribution of residuals (no strong skew/outliers), Equal vertical variance of residuals across x, Random sample/assignment.",
            examTip = "Check the residual plot for BOTH Linearity (no curve) and Equal SD (no megaphone/fan shape)."
        ),
        FlashcardItem(
            id = "u9_c03",
            unitId = "unit_9",
            type = FlashcardType.CALCULATOR,
            frontTitle = "Reading Computer Regression Output",
            frontPrompt = "How do you locate b, SE_b, t, and a one-sided p-value in Minitab/JMP output?",
            formula = "Explanatory row: Coef = b, SE Coef = SE_b, T = b / SE_b\nOne-sided p = (Two-sided P) / 2",
            backAnswer = "Ignore the Constant (intercept) row for slope inference! The printed P column is ALWAYS two-sided—divide by 2 if Hₐ is one-sided (and the sign of b matches Hₐ).",
            examTip = "Watch for 'R-sq' vs 'R-sq(adj)'—AP Statistics always uses unadjusted R-sq!"
        )
    )
}
