package com.in2it.cats.adapter.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.enums.ExceptionMessageEnum;
import com.in2it.cats.adapter.enums.StageEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.PipelineRepository;

@Service
@RequiredArgsConstructor
public class RestoreVerifier {


    private final PipelineRepository pipelineRepository;

    abstract class VerifierHandler {
        protected VerifierHandler next;
        public void setNext(VerifierHandler next)
        {
            this.next = next;
        }
        public abstract void verify(PipelineEntity sourcePipelineEntity,PipelineEntity targetPipelineEntity);
    }


    class StageAphaVerifier extends VerifierHandler {
        @Override
        public void verify(PipelineEntity sourcePipelineEntity,PipelineEntity targetPipelineEntity)
        {
            String sourceStage = sourcePipelineEntity.getStage();
          //  String sourceStatus = sourcePipelineEntity.getPipelineStatus();

            String targetStage = targetPipelineEntity.getStage();
          //  String targetStatus = targetPipelineEntity.getPipelineStatus();
            if (StageEnum.ALPHA.getValue().equals(sourceStage)) {
                if(targetStage.equals(StageEnum.ALPHA.getValue()) || targetStage.equals(StageEnum.BETA.getValue()) || targetStage.equals(StageEnum.RC.getValue()) || targetStage.equals(StageEnum.LIVE.getValue()))
                {
                    targetPipelineEntity.setCurrentTag(true);
                    sourcePipelineEntity.setCurrentTag(false);
                    pipelineRepository.save(targetPipelineEntity);
                    pipelineRepository.save(sourcePipelineEntity);
                }
                else {
                    throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
                }
            } else if (next != null) {
                next.verify(sourcePipelineEntity,targetPipelineEntity);
            }
        }

    }

    class StageBetaVerifier extends VerifierHandler {

        @Override
        public void verify(PipelineEntity sourcePipelineEntity,PipelineEntity targetPipelineEntity)
        {
            String sourceStage = sourcePipelineEntity.getStage();
          //  String sourceStatus = sourcePipelineEntity.getPipelineStatus();

            String targetStage = targetPipelineEntity.getStage();
        //    String targetStatus = targetPipelineEntity.getPipelineStatus();
            if (StageEnum.BETA.getValue().equals(sourceStage)) {
                if(targetStage.equals(StageEnum.BETA.getValue()) || targetStage.equals(StageEnum.RC.getValue()) || targetStage.equals(StageEnum.LIVE.getValue()))
                {
                    targetPipelineEntity.setCurrentTag(true);
                    sourcePipelineEntity.setCurrentTag(false);
                    pipelineRepository.save(targetPipelineEntity);
                    pipelineRepository.save(sourcePipelineEntity);
                }
                else {
                    throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
                }
            } else if (next != null) {
                next.verify(sourcePipelineEntity,targetPipelineEntity);
            }
        }
    }

    class StageRCVerifier extends VerifierHandler {

        @Override
        public void verify(PipelineEntity sourcePipelineEntity,PipelineEntity targetPipelineEntity)
        {
            String sourceStage = sourcePipelineEntity.getStage();
         //   String sourceStatus = sourcePipelineEntity.getPipelineStatus();

            String targetStage = targetPipelineEntity.getStage();
        //    String targetStatus = targetPipelineEntity.getPipelineStatus();
            if (StageEnum.RC.getValue().equals(sourceStage)) {
                if( targetStage.equals(StageEnum.RC.getValue()) || targetStage.equals(StageEnum.LIVE.getValue()))
                {
                    targetPipelineEntity.setCurrentTag(true);
                    sourcePipelineEntity.setCurrentTag(false);
                    pipelineRepository.save(targetPipelineEntity);
                    pipelineRepository.save(sourcePipelineEntity);
                }
                else {
                    throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
                }
            } else if (next != null) {
                next.verify(sourcePipelineEntity,targetPipelineEntity);
            }
        }
    }

    class StageLiveVerifier extends VerifierHandler {

        @Override
        public void verify(PipelineEntity sourcePipelineEntity,PipelineEntity targetPipelineEntity)
        {
            String sourceStage = sourcePipelineEntity.getStage();
            String sourceStatus = sourcePipelineEntity.getPipelineStatus();

            String targetStage = targetPipelineEntity.getStage();
            String targetStatus = targetPipelineEntity.getPipelineStatus();
            if (StageEnum.LIVE.getValue().equals(sourceStage)) {
                if(targetStage.equals(StageEnum.LIVE.getValue()))
                {
                    if(sourceStatus.equals(ConnectionStatusEnum.LIVE.getValue()))
                    {
                        if(targetStatus.equals(ConnectionStatusEnum.LIVE.getValue()))
                        {
                            targetPipelineEntity.setCurrentTag(true);
                            sourcePipelineEntity.setCurrentTag(false);
                            pipelineRepository.save(targetPipelineEntity);
                            pipelineRepository.save(sourcePipelineEntity);
                        }
                        else {
                            throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
                        }
                    }
                    else {
                        targetPipelineEntity.setCurrentTag(true);
                        sourcePipelineEntity.setCurrentTag(false);
                        pipelineRepository.save(targetPipelineEntity);
                        pipelineRepository.save(sourcePipelineEntity);
                    }
                }
                else {
                    throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
                }
            } else if (next != null) {
                next.verify(sourcePipelineEntity,targetPipelineEntity);
            }
        }
    }

     void verifyStage(String sourcePipelineId, String targetPipelineId)
    {
        PipelineEntity sourcePipelineEntity = pipelineRepository.findByPipelineId(sourcePipelineId);
        PipelineEntity targetPipelineEntity = pipelineRepository.findByPipelineId(targetPipelineId);

     //   String sourceStage = sourcePipelineEntity.getStage();
        String sourceStatus = sourcePipelineEntity.getPipelineStatus();

    //    String targetStage = targetPipelineEntity.getStage();
        String targetStatus = targetPipelineEntity.getPipelineStatus();



        if( !sourcePipelineEntity.isCurrentTag() || !sourcePipelineEntity.getGroupId().equals(targetPipelineEntity.getGroupId()) || sourceStatus.equals(ConnectionStatusEnum.DRAFT.getValue()) || targetStatus.equals(ConnectionStatusEnum.DRAFT.getValue()))
        {
            throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.RESTORE_VERIFICATION.getValue()), HttpStatus.NOT_ACCEPTABLE.toString(), "restore.verification");
        }


        VerifierHandler verifierAlpha = new StageAphaVerifier();
        VerifierHandler verifierBeta = new StageBetaVerifier();
        VerifierHandler verifierRC = new StageRCVerifier();
        VerifierHandler verifierLive = new StageLiveVerifier();

        verifierAlpha.setNext(verifierBeta);
        verifierBeta.setNext(verifierRC);
        verifierRC.setNext(verifierLive);

        verifierAlpha.verify(sourcePipelineEntity,targetPipelineEntity);

    }


}
