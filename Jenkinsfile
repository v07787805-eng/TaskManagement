
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
    }

    triggers {
        githubPush()
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Compiling Task Management API...'
                bat 'mvnw.cmd -B clean compile'
            }
        }

        stage('Test') {
            steps {
                echo 'Running JUnit tests...'
                bat 'mvnw.cmd -B test'
            }
        }

        stage('JaCoCo Coverage') {
            steps {
                echo 'Generating JaCoCo coverage report...'
                bat 'mvnw.cmd -B jacoco:report'
            }
        }

        stage('Publish Coverage') {
            steps {
                recordCoverage(
                    tools: [[
                        parser: 'JACOCO',
                        pattern: 'target/site/jacoco/jacoco.xml'
                    ]]
                )
            }
        }

        stage('Package') {
            steps {
                echo 'Packaging Task Management API...'
                bat 'mvnw.cmd -B -DskipTests package'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                echo 'Analyzing code with SonarQube...'

                withSonarQubeEnv('SonarQube') {
                    bat 'mvnw.cmd -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=TaskManagement -Dsonar.projectName=TaskManagement'
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml',
                  allowEmptyResults: true

            archiveArtifacts artifacts: 'target/*.jar',
                             allowEmptyArchive: true

            archiveArtifacts artifacts: 'target/site/jacoco/**',
                             allowEmptyArchive: true

            echo 'CI Pipeline execution completed.'
        }

        success {
            echo 'Task Management CI Pipeline SUCCESS!'
        }

        failure {
            echo 'Task Management CI Pipeline FAILED!'
        }
    }
}
