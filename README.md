# Phishing Email Detection Using Java

## Project Information

- **Course:** CSCI 377 – Computer Algorithms
- **Team Members:** Thiri Htet and Adham Mousa
- **Language:** Java
- **Topic:** A Simple Machine Learning Algorithm

## 1. Project Overview

This project implements a phishing email detection system using the Multinomial Naive Bayes algorithm and compares its performance with a traditional keyword-based detection algorithm.

The system includes a web interface that allows users to enter email content and receive predictions from both algorithms in real time.

## 2. Technologies Used

- Java 17
- Python
- Pandas and Scikit-learn
- HTML, CSS and JavaScript
- Java HTTP Server
- Git and GitHub

## 3. Dataset

The project uses the Nazario and Enron datasets from the Phishing Email Curated Datasets collection.

Dataset source: https://doi.org/10.5281/zenodo.8339691

| Dataset | Emails |
|---|---:|
| Total balanced dataset | 3,130 |
| Training dataset (80%) | 2,504 |
| Testing dataset (20%) | 626 |

The dataset was cleaned, balanced and divided using a stratified training and testing split.

## 4. Algorithms

### Multinomial Naive Bayes

- Tokenization and text normalization
- Word frequency calculation
- Class prior probabilities
- Laplace smoothing
- Log-probability calculation
- Email classification

### Keyword Detection

The baseline algorithm checks whether an email contains predefined suspicious keywords: urgent, password and verify.

## 5. Experimental Results

| Metric | Naive Bayes | Keyword Detection |
|---|---:|---:|
| Accuracy | 93.29% | 64.54% |
| Correct predictions | 584 | 404 |
| Incorrect predictions | 42 | 222 |
| False positives | 2 | 14 |
| False-positive rate | 0.64% | 4.47% |

### Runtime Comparison

| Input Size | Naive Bayes | Keyword Detection |
|---|---:|---:|
| 100 words | 2.042 µs | 0.628 µs |
| 1,000 words | 31.815 µs | 6.207 µs |
| 10,000 words | 177.449 µs | 62.626 µs |

Both algorithms have O(n) worst-case classification time complexity under expected constant-time hash lookups. Runtime measurements exclude training and tokenization.

## 6. Website Features

- Interactive email input
- Real-time email classification
- Naive Bayes prediction confidence
- Keyword-based prediction
- Overall model performance comparison

## 7. How to Run

### Prepare the Dataset

Download Enron.csv and Nazario.csv from the dataset source and place them inside the data folder.

Install the required Python libraries:

`pip3 install pandas scikit-learn`

Prepare the training and testing datasets:

`python3 data/prepare_dataset.py`

### Compile the Java Program

`javac src/*.java`

### Run the Evaluation

`java -cp src PhishingDetector`

### Start the Website

`java -cp src PhishingServer`

Open http://localhost:8080 in a web browser.

Run all commands from the project's root directory.

## 8. Limitations

- The dataset selection may introduce source-specific bias.
- The keyword baseline uses only three predefined keywords.
- The reported accuracy applies to the selected test dataset.
- Prediction confidence is not a calibrated guarantee of email safety.
- The application is an educational prototype, not a production email security system.

## 9. Conclusion

The experimental results demonstrate that Naive Bayes achieved higher accuracy and a lower false-positive rate than the keyword-based baseline on the selected dataset. Although keyword detection was faster, Naive Bayes provided better classification performance in this experiment.
