package com.example.data.curriculum

import com.example.data.model.FormulaEntry
import com.example.data.model.RefresherTopic
import com.example.data.model.StatsUnit
import com.example.data.model.WorkedExample

object ApStatsCurriculum {

    val units: List<StatsUnit> = listOf(
        StatsUnit(
            id = "unit_1",
            number = 1,
            shortTitle = "One-Variable Data",
            title = "Exploring One-Variable Data",
            examWeight = "15–23% of Exam",
            summary = "Distributions, SOCS descriptions, center, spread, outliers, z-scores, and Normal models."
        ),
        StatsUnit(
            id = "unit_2",
            number = 2,
            shortTitle = "Two-Variable Data",
            title = "Exploring Two-Variable Data",
            examWeight = "5–7% of Exam",
            summary = "Scatterplots, correlation r, least-squares regression lines, residuals, and R²."
        ),
        StatsUnit(
            id = "unit_3",
            number = 3,
            shortTitle = "Collecting Data",
            title = "Collecting Data & Design",
            examWeight = "12–15% of Exam",
            summary = "Random sampling methods, sources of bias, experimental design, blocking, and scope of inference."
        ),
        StatsUnit(
            id = "unit_4",
            number = 4,
            shortTitle = "Probability & RVs",
            title = "Probability & Random Variables",
            examWeight = "10–20% of Exam",
            summary = "Conditional probability, independence, discrete random variables, binomial, and geometric models."
        ),
        StatsUnit(
            id = "unit_5",
            number = 5,
            shortTitle = "Sampling Distributions",
            title = "Sampling Distributions & CLT",
            examWeight = "7–12% of Exam",
            summary = "Sampling variability, distributions of p̂ and x̄, Central Limit Theorem, and 10% condition."
        ),
        StatsUnit(
            id = "unit_6",
            number = 6,
            shortTitle = "Proportions Inference",
            title = "Inference for Categorical Data: Proportions",
            examWeight = "12–15% of Exam",
            summary = "1-Prop and 2-Prop z-intervals and z-tests, margin of error, Type I/II errors, and power."
        ),
        StatsUnit(
            id = "unit_7",
            number = 7,
            shortTitle = "Means Inference",
            title = "Inference for Quantitative Data: Means",
            examWeight = "10–18% of Exam",
            summary = "t-distributions, 1-sample, paired, and 2-sample t-intervals and significance tests."
        ),
        StatsUnit(
            id = "unit_8",
            number = 8,
            shortTitle = "Chi-Square Tests",
            title = "Inference for Categorical Data: Chi-Square",
            examWeight = "2–5% of Exam",
            summary = "Chi-square goodness of fit, homogeneity, and independence tests for counts."
        ),
        StatsUnit(
            id = "unit_9",
            number = 9,
            shortTitle = "Slope Inference",
            title = "Inference for Quantitative Data: Slopes",
            examWeight = "2–5% of Exam",
            summary = "Linear regression t-intervals and t-tests for true slope β, LINE conditions, and output tables."
        )
    )

    fun unitById(unitId: String): StatsUnit =
        units.firstOrNull { it.id == unitId } ?: units.first()

    val refresherTopics: List<RefresherTopic> = listOf(
        RefresherTopic(
            id = "ref_unit_1",
            unitId = "unit_1",
            title = "Describing Distributions & Normal Models",
            subtitle = "SOCS, resistant vs. non-resistant measures, and standardized scores",
            readMinutes = 4,
            keyPoints = listOf(
                "Always describe quantitative distributions in context with SOCS: Shape, Outliers/unusual features, Center, and Spread.",
                "Use Mean & Standard Deviation for symmetric distributions without outliers; use Median & IQR for skewed distributions or when outliers are present.",
                "In a right-skewed distribution, the mean is pulled toward the right tail (Mean > Median); in a left-skewed distribution, Mean < Median.",
                "Adding a constant c shifts measures of center/position by c, but does NOT change spread (SD, IQR, range). Multiplying by b scales both center and spread by |b|."
            ),
            conditionsChecklist = listOf(
                "Check context: include variable name and units in every FRQ sentence.",
                "Verify Normal model before applying 68–95–99.7 rule or normalcdf.",
                "When comparing two distributions, use explicit comparative words ('greater than', 'more variable than')."
            ),
            formulas = listOf(
                FormulaEntry("Sample Mean", "x̄ = (1 / n) · Σ xᵢ", "n = sample size, xᵢ = observations"),
                FormulaEntry("Sample Standard Deviation", "sₓ = √[ Σ (xᵢ − x̄)² / (n − 1) ]", "Measures typical distance from the mean"),
                FormulaEntry("Interquartile Range & Fences", "IQR = Q₃ − Q₁  |  Outliers: < Q₁ − 1.5·IQR or > Q₃ + 1.5·IQR", "Resistant measure of middle 50% spread"),
                FormulaEntry("Standardized Score (z-score)", "z = (x − μ) / σ", "Number of standard deviations above/below mean")
            ),
            workedExample = WorkedExample(
                scenario = "AP exam scores on a mock quiz follow N(μ = 74, σ = 8). A student scores 86.",
                question = "Find the student's z-score and approximate percentile.",
                steps = listOf(
                    "Compute z = (86 − 74) / 8 = 12 / 8 = +1.50.",
                    "A z-score of +1.50 means the score is 1.50 standard deviations above the mean.",
                    "Using normalcdf(lower = -1E99, upper = 1.50, μ = 0, σ = 1) ≈ 0.9332."
                ),
                conclusion = "The student scored at approximately the 93rd percentile."
            ),
            commonPitfalls = listOf(
                "Listing statistics for two groups without explicitly comparing them ('Group A median is 12, Group B is 15' loses credit unless you say 'Group B has a higher median').",
                "Claiming a distribution is 'Normal' when it is only roughly symmetric—say 'approximately Normal' only when justified."
            )
        ),
        RefresherTopic(
            id = "ref_unit_2",
            unitId = "unit_2",
            title = "Linear Regression & Residuals",
            subtitle = "Correlation r, LSRL predictions, R², and influential observations",
            readMinutes = 4,
            keyPoints = listOf(
                "Describe scatterplots with DUFS: Direction, Unusual features, Form (linear/curved), and Strength.",
                "Correlation r (−1 ≤ r ≤ 1) has NO units, is unchanged by linear rescaling or swapping x and y, and measures ONLY linear strength.",
                "The Least-Squares Regression Line (LSRL) minimizes the sum of squared residuals Σ(y − ŷ)² and always passes through (x̄, ȳ).",
                "A residual plot with random scatter around 0 supports a linear model; a curved pattern indicates a nonlinear relationship."
            ),
            conditionsChecklist = listOf(
                "Always include the hat on ŷ (predicted y) when writing an LSRL equation.",
                "Never extrapolate far beyond the domain of observed x-values.",
                "Remember: correlation does not imply causation without a randomized experiment."
            ),
            formulas = listOf(
                FormulaEntry("LSRL Equation", "ŷ = a + bx", "a = y-intercept, b = slope, ŷ = predicted response"),
                FormulaEntry("Slope & Intercept", "b = r · (sᵧ / sₓ)  |  a = ȳ − b·x̄", "Connects correlation r to regression slope b"),
                FormulaEntry("Residual", "Residual = y − ŷ  (Actual − Predicted)", "Positive residual = model underpredicted"),
                FormulaEntry("Coefficient of Determination", "R² = r²", "Proportion of variation in y explained by linear relationship with x")
            ),
            workedExample = WorkedExample(
                scenario = "Study hours (x) and quiz score (y) have ŷ = 58.2 + 4.5x, r = 0.82. One student studied 6 hours and scored 81.",
                question = "Interpret the slope and calculate the residual for this student.",
                steps = listOf(
                    "Slope interpretation: For each additional 1 hour of study, predicted quiz score increases by 4.5 points, on average.",
                    "Predicted score: ŷ = 58.2 + 4.5(6) = 85.2.",
                    "Residual = Actual − Predicted = 81 − 85.2 = −4.2 points."
                ),
                conclusion = "The LSRL overpredicted this student's score by 4.2 points; R² = 0.82² = 67.2% of variation in scores is explained."
            ),
            commonPitfalls = listOf(
                "Writing deterministic slope language ('score increases by 4.5') instead of 'predicted score increases by 4.5, on average'.",
                "Confusing residual standard deviation s with correlation r—s is the typical prediction error in units of y."
            )
        ),
        RefresherTopic(
            id = "ref_unit_3",
            unitId = "unit_3",
            title = "Sampling Methods & Experimental Design",
            subtitle = "Avoiding bias, randomization, blocking, and scope of inference",
            readMinutes = 4,
            keyPoints = listOf(
                "Stratified random sampling divides into homogeneous strata and samples from EVERY stratum (reduces variability). Cluster sampling divides into heterogeneous clusters and samples ENTIRE selected clusters (saves cost).",
                "Random selection from a population allows generalizing results to that population. Random assignment to treatments allows inferring cause-and-effect.",
                "Four pillars of a well-designed experiment: Comparison (control group), Random assignment, Replication (enough experimental units), and Control of extraneous variables.",
                "Blocking is to experiments what stratifying is to sampling: group units by a variable strongly associated with the response, then randomly assign treatments within each block."
            ),
            conditionsChecklist = listOf(
                "When explaining bias, state BOTH the mechanism AND the direction (overestimate or underestimate).",
                "Distinguish observational study (no treatments imposed) from experiment (treatments actively imposed).",
                "Clearly state whether blinding / placebo control prevents response or evaluator bias."
            ),
            formulas = listOf(
                FormulaEntry("Scope of Inference Grid", "Random Selection → Generalize to Population", "Random Assignment → Establish Cause & Effect"),
                FormulaEntry("Matched Pairs Design", "Block size = 2 (or each subject receives both treatments in random order)", "Eliminates subject-to-subject variation")
            ),
            workedExample = WorkedExample(
                scenario = "A school surveys 50 volunteers from the honor roll about nightly homework hours.",
                question = "Identify the bias and state its likely direction.",
                steps = listOf(
                    "Volunteers from the honor roll are not randomly selected from all students (undercoverage + voluntary response bias).",
                    "Honor roll students likely take heavier course loads and spend more time on homework than typical students."
                ),
                conclusion = "This sampling method will likely OVERESTIMATE the true mean nightly homework hours of all students."
            ),
            commonPitfalls = listOf(
                "Saying 'increase sample size' fixes bias—larger biased samples only make the biased estimate more precise, never unbiased.",
                "Saying 'randomly assign subjects into blocks'—subjects are grouped into blocks by a pre-existing trait, NOT randomly assigned to blocks."
            )
        ),
        RefresherTopic(
            id = "ref_unit_4",
            unitId = "unit_4",
            title = "Probability, Random Variables & Binomial",
            subtitle = "Conditional probability, combining RVs, and BINS conditions",
            readMinutes = 5,
            keyPoints = listOf(
                "Mutually exclusive events cannot happen together: P(A ∩ B) = 0. Two events with positive probabilities CANNOT be both mutually exclusive and independent.",
                "Independent events satisfy P(A | B) = P(A) and P(A ∩ B) = P(A)·P(B).",
                "When combining independent random variables X and Y, means add or subtract, but VARIANCES ALWAYS ADD: Var(X ± Y) = σₓ² + σᵧ².",
                "Check BINS for Binomial (Binary, Independent, fixed Number n, Same probability p) and BITS for Geometric (trials until first success)."
            ),
            conditionsChecklist = listOf(
                "Verify independence before multiplying probabilities or adding variances.",
                "For Binomial without replacement, verify the 10% condition (n ≤ 0.10·N).",
                "Label calculator inputs clearly on FRQs (e.g., binomcdf with n = 20, p = 0.35, k = 8)."
            ),
            formulas = listOf(
                FormulaEntry("General Addition Rule", "P(A ∪ B) = P(A) + P(B) − P(A ∩ B)", "Prevents double-counting overlap"),
                FormulaEntry("Conditional Probability", "P(A | B) = P(A ∩ B) / P(B)", "Probability of A given B occurred"),
                FormulaEntry("Combining Independent RVs", "μ(X ± Y) = μₓ ± μᵧ  |  σ(X ± Y) = √(σₓ² + σᵧ²)", "Variances add even when subtracting RVs!"),
                FormulaEntry("Binomial Mean & SD", "μₓ = n·p  |  σₓ = √[ n·p·(1 − p) ]", "P(X = k) = C(n,k) · pᵏ · (1 − p)ⁿ⁻ᵏ"),
                FormulaEntry("Geometric Mean & SD", "μₓ = 1 / p  |  σₓ = √(1 − p) / p", "P(X = k) = (1 − p)ᵏ⁻¹ · p")
            ),
            workedExample = WorkedExample(
                scenario = "An archer hits the bullseye on 70% of independent shots and takes 10 shots.",
                question = "Find the probability of hitting at least 8 bullseyes and the expected number of hits.",
                steps = listOf(
                    "BINS satisfied: X ~ Binomial(n = 10, p = 0.70).",
                    "P(X ≥ 8) = 1 − P(X ≤ 7) = 1 − binomcdf(10, 0.70, 7) ≈ 1 − 0.6172 = 0.3828.",
                    "Expected hits: μₓ = n·p = 10(0.70) = 7.0 bullseyes."
                ),
                conclusion = "There is a 38.3% chance of at least 8 bullseyes, with an expected 7.0 hits."
            ),
            commonPitfalls = listOf(
                "Adding standard deviations directly instead of adding variances and taking the square root.",
                "Using binomcdf(n, p, 8) for P(X ≥ 8) instead of 1 − binomcdf(n, p, 7)."
            )
        ),
        RefresherTopic(
            id = "ref_unit_5",
            unitId = "unit_5",
            title = "Sampling Distributions & CLT",
            subtitle = "Center, spread, and shape of p̂ and x̄ distributions",
            readMinutes = 4,
            keyPoints = listOf(
                "A sampling distribution describes the values a statistic (p̂ or x̄) takes across ALL possible random samples of size n from the same population.",
                "As sample size n increases, sampling variability (standard deviation of the statistic) decreases by a factor of 1/√n—quadrupling n cuts SD in half.",
                "An estimator is unbiased if the mean of its sampling distribution equals the true population parameter (μ_p̂ = p, μ_x̄ = μ).",
                "Central Limit Theorem (CLT): For quantitative data with ANY population shape, x̄ is approximately Normal when n ≥ 30."
            ),
            conditionsChecklist = listOf(
                "10% Condition (n ≤ 0.10·N): required to use standard deviation formulas when sampling without replacement.",
                "Large Counts for p̂: np ≥ 10 AND n(1 − p) ≥ 10 ensures approximately Normal shape.",
                "Normal/Large Sample for x̄: population is Normal OR n ≥ 30 (CLT)."
            ),
            formulas = listOf(
                FormulaEntry("Sampling Distribution of p̂", "μ_p̂ = p  |  σ_p̂ = √[ p(1 − p) / n ]", "Approx. Normal if np ≥ 10 and n(1−p) ≥ 10"),
                FormulaEntry("Sampling Distribution of x̄", "μ_x̄ = μ  |  σ_x̄ = σ / √n", "Approx. Normal if pop. Normal or n ≥ 30"),
                FormulaEntry("Difference of Proportions", "σ_(p̂₁ − p̂₂) = √[ p₁(1−p₁)/n₁ + p₂(1−p₂)/n₂ ]", "Requires independent random samples")
            ),
            workedExample = WorkedExample(
                scenario = "Delivery times have μ = 28 min, σ = 6 min (right-skewed). A random sample of n = 36 orders is taken.",
                question = "Find P(x̄ > 30).",
                steps = listOf(
                    "Since n = 36 ≥ 30, by CLT x̄ is approximately Normal.",
                    "μ_x̄ = 28, σ_x̄ = 6 / √36 = 1.0 min.",
                    "z = (30 − 28) / 1.0 = +2.00 → normalcdf(2.00, 1E99) ≈ 0.0228."
                ),
                conclusion = "There is about a 2.28% chance the sample mean delivery time exceeds 30 minutes."
            ),
            commonPitfalls = listOf(
                "Applying the CLT to individual observations X instead of the sample mean x̄.",
                "Forgetting to check the 10% condition when justifying the SD formula."
            )
        ),
        RefresherTopic(
            id = "ref_unit_6",
            unitId = "unit_6",
            title = "Inference for Proportions",
            subtitle = "Confidence intervals, z-tests, p-values, errors, and power",
            readMinutes = 5,
            keyPoints = listOf(
                "A C% confidence interval estimates a population parameter: 'We are C% confident that the interval from ___ to ___ captures the true proportion of [context].'",
                "Confidence level C% means: in repeated random samples of the same size, about C% of constructed intervals will capture the true parameter.",
                "A p-value is the probability of getting a test statistic as extreme or more extreme than observed, ASSUMING H₀ is true.",
                "Type I Error (α): rejecting a true H₀. Type II Error (β): failing to reject a false H₀. Power = 1 − β = probability of correctly rejecting a false H₀."
            ),
            conditionsChecklist = listOf(
                "Random: random sample or randomized experiment.",
                "10% Condition (if sampling without replacement): n ≤ 0.10·N.",
                "Large Counts: use n·p̂ ≥ 10 & n(1−p̂) ≥ 10 for intervals; use n·p₀ ≥ 10 & n(1−p₀) ≥ 10 for 1-prop z-tests."
            ),
            formulas = listOf(
                FormulaEntry("1-Prop z-Interval", "p̂ ± z* · √[ p̂(1 − p̂) / n ]", "z* = 1.645 (90%), 1.960 (95%), 2.576 (99%)"),
                FormulaEntry("1-Prop z-Test Statistic", "z = (p̂ − p₀) / √[ p₀(1 − p₀) / n ]", "Use hypothesized p₀ in denominator"),
                FormulaEntry("2-Prop z-Test Pooled p̂c", "p̂c = (x₁ + x₂) / (n₁ + n₂)", "SE_pooled = √[ p̂c(1−p̂c) · (1/n₁ + 1/n₂) ]"),
                FormulaEntry("Sample Size for Margin of Error", "n ≥ (z* / ME)² · p*(1 − p*)", "Use conservative p* = 0.5 when unknown")
            ),
            workedExample = WorkedExample(
                scenario = "In an SRS of 200 students, 130 prefer morning exams (p̂ = 0.65). Test H₀: p = 0.60 vs Hₐ: p > 0.60 at α = 0.05.",
                question = "Compute z and state your conclusion.",
                steps = listOf(
                    "Conditions: SRS given; 200 ≤ 10% of students; 200(0.60) = 120 ≥ 10 and 200(0.40) = 80 ≥ 10.",
                    "z = (0.65 − 0.60) / √(0.60·0.40 / 200) = 0.05 / 0.03464 = 1.44.",
                    "p-value = P(Z ≥ 1.44) = 0.0749 > α = 0.05."
                ),
                conclusion = "Because p-value = 0.0749 > 0.05, fail to reject H₀. There is not convincing evidence that more than 60% of students prefer morning exams."
            ),
            commonPitfalls = listOf(
                "Writing hypotheses in terms of sample statistics (p̂) instead of population parameters (p).",
                "Saying 'accept H₀' or 'prove Hₐ'—always say 'fail to reject H₀' or 'convincing evidence for Hₐ'."
            )
        ),
        RefresherTopic(
            id = "ref_unit_7",
            unitId = "unit_7",
            title = "Inference for Means (t-Procedures)",
            subtitle = "When to use t vs. z, paired vs. two-sample t-tests",
            readMinutes = 4,
            keyPoints = listOf(
                "Because population standard deviation σ is almost never known, we use sample s and the t-distribution with degrees of freedom df = n − 1.",
                "The t-distribution is symmetric and bell-shaped with heavier tails than Normal; as df increases, t approaches the standard Normal distribution.",
                "Use a PAIRED t-procedure when two measurements come from the same individual (before/after) or matched pairs—analyze the single list of differences d = x₁ − x₂.",
                "Use a TWO-SAMPLE t-procedure only when two samples are completely independent."
            ),
            conditionsChecklist = listOf(
                "Random: random sample(s) or randomized experiment.",
                "10% Condition for sampling without replacement.",
                "Normal/Large Sample: population Normal, OR n ≥ 30, OR sample graph shows NO strong skewness or outliers (when n < 30)."
            ),
            formulas = listOf(
                FormulaEntry("1-Sample t-Interval", "x̄ ± t* · (s / √n)", "df = n − 1"),
                FormulaEntry("1-Sample t-Test Statistic", "t = (x̄ − μ₀) / (s / √n)", "Paired t uses d̄, s_d, and μ_d = 0"),
                FormulaEntry("2-Sample t-Interval", "(x̄₁ − x̄₂) ± t* · √(s₁²/n₁ + s₂²/n₂)", "Use calculator Welch df or conservative min(n₁−1, n₂−1)")
            ),
            workedExample = WorkedExample(
                scenario = "16 runners test new shoes: mean improvement d̄ = 1.8 sec, s_d = 2.4 sec, no strong skew or outliers.",
                question = "Construct a 95% confidence interval for true mean improvement μ_d.",
                steps = listOf(
                    "Procedure: 1-sample t-interval for μ_d with df = 16 − 1 = 15 → t* = 2.131.",
                    "SE = 2.4 / √16 = 0.60 sec; Margin of Error = 2.131 × 0.60 = 1.28 sec.",
                    "Interval: 1.8 ± 1.28 = (0.52, 3.08) seconds."
                ),
                conclusion = "We are 95% confident the true mean improvement in run time is between 0.52 and 3.08 seconds."
            ),
            commonPitfalls = listOf(
                "Using a 2-sample t-test on before-and-after measurements from the same subjects (violates independence—must use paired t!).",
                "Forgetting to inspect a dotplot/boxplot of the sample when n < 30."
            )
        ),
        RefresherTopic(
            id = "ref_unit_8",
            unitId = "unit_8",
            title = "Chi-Square Tests for Categorical Counts",
            subtitle = "Goodness of Fit, Homogeneity, and Independence",
            readMinutes = 4,
            keyPoints = listOf(
                "Chi-square distributions are right-skewed and non-negative (χ² ≥ 0); p-values are ALWAYS upper-tail areas P(χ² ≥ test stat).",
                "Goodness of Fit (GOF): 1 sample, 1 categorical variable compared to claimed proportions; df = categories − 1.",
                "Homogeneity: 2+ independent populations (or treatment groups), 1 categorical variable; df = (rows − 1)(cols − 1).",
                "Independence: 1 sample from 1 population, 2 categorical variables tested for association; df = (rows − 1)(cols − 1)."
            ),
            conditionsChecklist = listOf(
                "Random: random sample(s) or random assignment.",
                "10% Condition (when sampling without replacement).",
                "Large Counts: ALL EXPECTED counts must be ≥ 5 (NOT observed counts!)."
            ),
            formulas = listOf(
                FormulaEntry("Chi-Square Test Statistic", "χ² = Σ [ (Observed − Expected)² / Expected ]", "Sum over all cells or categories"),
                FormulaEntry("Two-Way Expected Count", "Expected = (Row Total × Column Total) / Table Total", "Used for Homogeneity and Independence"),
                FormulaEntry("Degrees of Freedom", "GOF: df = k − 1  |  Two-Way: df = (r − 1)(c − 1)", "Never uses sample size n!")
            ),
            workedExample = WorkedExample(
                scenario = "A candy maker claims 4 colors are equally distributed (25% each). In 80 candies, observed counts are 26, 18, 22, 14.",
                question = "Calculate χ² and df.",
                steps = listOf(
                    "Expected count per color = 80 × 0.25 = 20 (all ≥ 5).",
                    "χ² = (26−20)²/20 + (18−20)²/20 + (22−20)²/20 + (14−20)²/20 = 1.8 + 0.2 + 0.2 + 1.8 = 4.0.",
                    "df = 4 − 1 = 3 → χ²cdf(4.0, 1E99, 3) ≈ 0.2615."
                ),
                conclusion = "Fail to reject H₀ (p = 0.2615); not convincing evidence that color proportions differ from 25% each."
            ),
            commonPitfalls = listOf(
                "Checking that OBSERVED counts ≥ 5 instead of EXPECTED counts ≥ 5.",
                "Confusing Homogeneity (multiple samples, 1 variable) with Independence (1 sample, 2 variables)."
            )
        ),
        RefresherTopic(
            id = "ref_unit_9",
            unitId = "unit_9",
            title = "Inference for Linear Regression Slopes",
            subtitle = "Testing H₀: β = 0, LINE conditions, and computer output",
            readMinutes = 4,
            keyPoints = listOf(
                "Use a t-interval or t-test for the true population slope β with degrees of freedom df = n − 2.",
                "Read computer regression output carefully: the row for the explanatory variable gives Coef (b), SE Coef (SE_b), T (t = b / SE_b), and P (two-sided p-value).",
                "Remember: if your alternative hypothesis is one-sided (Hₐ: β > 0 or β < 0), divide the computer output's two-sided p-value by 2!",
                "Check all 5 LINE conditions before running slope inference."
            ),
            conditionsChecklist = listOf(
                "L — Linear: scatterplot looks linear & residual plot shows no curved pattern.",
                "I — Independent: random sampling + 10% condition.",
                "N — Normal: histogram/dotplot of residuals has no strong skew or outliers.",
                "E — Equal SD: residual plot shows roughly constant vertical spread across x.",
                "R — Random: data come from a random sample or randomized experiment."
            ),
            formulas = listOf(
                FormulaEntry("Confidence Interval for Slope β", "b ± t* · SE_b", "df = n − 2"),
                FormulaEntry("t-Test Statistic for Slope β", "t = (b − β₀) / SE_b", "Usually β₀ = 0 (no linear relationship)")
            ),
            workedExample = WorkedExample(
                scenario = "Computer output for n = 22 observations gives Slope Coef = 2.40, SE Coef = 0.80, T = 3.00, P = 0.007.",
                question = "Construct a 95% CI for true slope β and interpret.",
                steps = listOf(
                    "df = n − 2 = 20 → t* = 2.086.",
                    "Interval: 2.40 ± 2.086(0.80) = 2.40 ± 1.669 = (0.731, 4.069)."
                ),
                conclusion = "We are 95% confident that the true slope β relating x and y is between 0.731 and 4.069. Since 0 is not in the interval, there is convincing evidence of a positive linear relationship."
            ),
            commonPitfalls = listOf(
                "Using df = n − 1 instead of df = n − 2 for linear regression inference.",
                "Using the Constant (y-intercept) row from computer output instead of the explanatory variable's row."
            )
        )
    )
}
