
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    stages {

        // 1. Checkout
        stage('Checkout') {
            steps {
                echo 'Checking out AffiliateLink from GitHub...'
                checkout scm
            }
        }

        // 2. Environment Information
        stage('Environment Info') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                            echo "========== JAVA =========="
                            java -version

                            echo "========== MAVEN =========="
                            mvn -version

                            echo "========== DOCKER =========="
                            docker --version || true
                            docker ps || true

                            echo "========== GIT =========="
                            git rev-parse --short HEAD
                        '''
                    } else {
                        bat '''
                            @echo off

                            echo ========== JAVA ==========
                            java -version

                            echo ========== MAVEN ==========
                            mvn -version

                            echo ========== DOCKER ==========
                            docker --version
                            if errorlevel 1 echo Docker CLI unavailable

                            docker ps
                            if errorlevel 1 echo Docker daemon unavailable

                            echo ========== GIT ==========
                            git rev-parse --short HEAD
                        '''
                    }
                }
            }
        }

        // 3. Clean and Build
        stage('Build') {
            steps {
                echo 'Cleaning and compiling AffiliateLink...'

                script {
                    if (isUnix()) {
                        sh 'mvn -B clean compile'
                    } else {
                        bat 'mvn -B clean compile'
                    }
                }
            }
        }

        // 4. Tests
        stage('Test') {
            steps {
                echo 'Running all AffiliateLink tests...'

                script {
                    if (isUnix()) {
                        sh 'mvn -B -e -DtrimStackTrace=false test'
                    } else {
                        bat 'mvn -B -e -DtrimStackTrace=false test'
                    }
                }
            }

            post {
                always {
                    junit(
                        allowEmptyResults: true,
                        testResults: '**/target/surefire-reports/TEST-*.xml'
                    )

                    archiveArtifacts(
                        artifacts: '**/target/surefire-reports/*',
                        allowEmptyArchive: true
                    )
                }
            }
        }

        // 5. Package
        stage('Package') {
            steps {
                echo 'Packaging AffiliateLink WAR...'

                script {
                    if (isUnix()) {
                        sh 'mvn -B package -DskipTests'
                    } else {
                        bat 'mvn -B package -DskipTests'
                    }
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts(
                artifacts: 'target/*.war,target/site/jacoco/**',
                allowEmptyArchive: true
            )
        }

        success {
            echo 'AffiliateLink CI: SUCCESS'
        }

        failure {
            echo 'AffiliateLink CI: FAILED'
            echo 'Check Test Results and Surefire reports for the root cause.'
        }
    }
}
