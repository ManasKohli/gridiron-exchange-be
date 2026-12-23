# 7. Demo-only AWS via Terraform apply/destroy

## Status

Accepted

## Context

This is a personal portfolio project, not a product with real users or uptime commitments. EKS control
planes, NAT gateways, load balancers, and MSK all bill hourly regardless of traffic. Keeping a full AWS
environment running continuously would cost real money for no benefit, since the only thing that needs
to be always-on is the static React frontend (S3 + CloudFront, in the other repo).

## Decision

AWS infrastructure is defined entirely in Terraform (state in S3) and is only ever brought up for a
bounded demo session: `terraform apply` provisions VPC/EKS/RDS/ECR, Argo CD syncs the same Helm charts
used locally, a walkthrough is recorded, then `terraform destroy` tears it all down the same day. Day
to day, development runs on Docker Compose, then kind — never on AWS.

## Consequences

- Near-zero ongoing AWS cost; the recorded demo video is the durable artifact, not a live environment.
- Forces the Helm charts to be genuinely environment-agnostic (same charts for kind and EKS), since they
  can't be hand-tuned against a long-lived cluster.
- Cost-control choices follow from this: public subnets with no NAT gateway, Spot node group, one small
  RDS instance, Strimzi instead of MSK for the demo.
- Trade-off: no long-lived staging environment to catch environment drift between demos — acceptable
  given there is no ongoing production traffic to protect.
