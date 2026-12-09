
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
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

        stage('Package') {
            steps {
                echo 'Creating Spring Boot JAR...'
                bat 'mvnw.cmd -B -DskipTests package'
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml',
                  allowEmptyResults: true

            archiveArtifacts artifacts: 'target/*.jar',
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
