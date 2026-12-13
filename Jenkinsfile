pipeline {

    agent any

    parameters {

        choice(
                name: 'ENVIRONMENT',
                choices: [
                        'qa',
                        'uat',
                        'prod'
                ],
                description: 'Select Environment'
        )

        choice(
                name: 'BROWSER',
                choices: [
                        'chrome',
                        'edge',
                        'firefox'
                ],
                description: 'Select Browser'
        )
    }

    stages {

        stage('Checkout') {

            steps {

                git branch: 'main',
                    url: 'https://github.com/Malleshgoud/Selenium-POM-Jenkins-Integration.git'
            }
        }

        stage('Build & Test') {

            steps {

                bat """
                mvn clean test ^
                -Denv=${params.ENVIRONMENT} ^
                -Dbrowser=${params.BROWSER}
                """
            }
        }
    }

    post {

        always {

            archiveArtifacts(
                    artifacts: 'reports/**,screenshots/**,logs/**',
                    allowEmptyArchive: true)

            publishHTML(target: [
                    allowMissing: true,
                    alwaysLinkToLastBuild: true,
                    keepAll: true,
                    reportDir: 'reports',
                    reportFiles: 'TestExecutionReport.html',
                    reportName: 'Automation Test Report'
            ])
        }
    }
}