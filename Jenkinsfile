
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
                bat 'mvnw.cmd -B clean compile'
            }
        }

        stage('Test') {
            steps {
                bat 'mvnw.cmd -B test'
            }
        }

        stage('JaCoCo Coverage') {
            steps {
                bat 'mvnw.cmd -B jacoco:report'
            }
        }

        stage('Package') {
            steps {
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

            archiveArtifacts artifacts: 'target/site/jacoco/**',
                             allowEmptyArchive: true

            echo 'CI Pipeline completed.'
        }

        success {
            echo 'Task Management CI Pipeline SUCCESS!'
        }

        failure {
            echo 'Task Management CI Pipeline FAILED!'
        }
    }
}
