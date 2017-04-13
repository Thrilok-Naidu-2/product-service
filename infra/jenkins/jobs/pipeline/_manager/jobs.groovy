def makeJob = { name ->
    pipelineJob(name) {
        wrappers {
            buildUserVars()
        }

        parameters {
            //booleanParam('Action', true)
           activeChoiceParam('Action') {
                description('Choose the action please')
                choiceType('RADIO')
                groovyScript {
                    script('''return[
'Build with all tests',
'Build with excluding tests:selected'
]
					''')
                }
            }
            activeChoiceReactiveParam('Exclude_Tests') {
                choiceType('CHECKBOX')
                groovyScript {
                  script('''if (Action.equals("Build with all tests")) {
return ["None:selected"]
} else {
return [
"test:selected", 
"integrationTest:selected", 
"acceptanceTest:selected"
]
}
                     ''')
                }
                referencedParameter('Action')
                  }
    	}
 

        environmentVariables { 
          keepBuildVariables(true)
          keepSystemVariables(true)
        }

        definition {
            cpsScm {
                scriptPath('ci/jobs/pipeline/product-service/Jenkinsfile')
                scm {
                    git {
                      remote { url('git@github.com:DigitalInnovation/product-service.git') }
                      branch('master')
                    }
                }
            }
        }
    }
}


makeJob("product-service-build-adhoc")
