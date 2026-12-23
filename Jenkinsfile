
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
                echo 'Checking out AffiliateLink source code...'
                checkout scm
            }
        }

        // 2. Environment Information
        stage('Environment Info') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                            echo "===== JAVA ====="
                            java -version

                            echo "===== MAVEN ====="
                            mvn -version

                            echo "===== DOCKER ====="
                            docker --version
                            docker ps
                        '''
                    } else {
                        bat '''
                            echo ===== JAVA =====
                            java -version

                            echo ===== MAVEN =====
                            mvn -version

                            echo ===== DOCKER =====
                            docker --version
                            docker ps
                        '''
                    }
                }
            }
        }

        // 3. Clean and Compile
        stage('Build') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn clean compile'
                    } else {
                        bat 'mvn clean compile'
                    }
                }
            }
        }

        // 4. Run Tests
        stage('Test') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn test'
                    } else {
                        bat 'mvn test'
                    }
                }
            }
            post {
                always {
                    junit(
                        allowEmptyResults: false,
                        testResults: '**/target/surefire-reports/TEST-*.xml'
                    )
                }
            }
        }

        // 5. Package Application
        stage('Package') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn package -DskipTests'
                    } else {
                        bat 'mvn package -DskipTests'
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
            echo 'AffiliateLink CI: FAILED - Check the stage logs and test reports.'
        }
    }
}
