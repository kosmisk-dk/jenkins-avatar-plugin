#!/bin/bash

exec mvn --settings ${0%/*}/settings.xml "$@"


