/*
 Copyright 2026 sbeholder6684@gmail.com

 Licensed under the Apache License, Version 2.0 (the "License");
 you may not use this file except in compliance with the License.
 You may obtain a copy of the License at
    http://www.apache.org/licenses/LICENSE-2.0
 Unless required by applicable law or agreed to in writing,
 software distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and limitations under the License.
 */
package egovframework.rte.tex.adapter;

import com.auth0.jwt.interfaces.Claim;
import egovframework.rte.fdl.security.userdetails.EgovUserDetails;
import egovframework.rte.psl.dataaccess.util.EgovMap;
import egovframework.rte.tex.mbr.service.EgovMemberService;
import egovframework.rte.tex.mbr.service.MemberVO;
import io.github.sbeholder32167.oidctemplate.client.adapter.ClientAuthConvertAdapter;
import io.github.sbeholder32167.oidctemplate.client.OIDCTokenTransferObject;
import io.github.sbeholder32167.oidctemplate.client.config.provider.OIDCProviderConfig;
import io.github.sbeholder32167.oidctemplate.client.exception.TokenConvertException;
import io.github.sbeholder32167.oidctemplate.core.rest.RestfulUtil;
import io.github.sbeholder32167.oidctemplate.core.util.OIDCUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Legacy Session을 생성.<br>
 *
 * <p>OIDC Token의 내용으로 Legacy Session을 생성한다.<br/>
 * 생성하는 Legacy Session은 Legacy Client에서 사용되는 객체를 그대로 구현한다.<br/>
 * Kakao Developers에서 nickname 항목의 개인정보 요청이 필요.<br/>
 * Kakao Provider Example Class.</p>
 *
 * 2026-12-26 v1.0.1 fixed import errors.
 *
 * @author sbeholder6684
 * @version 1.0.1
 * @since 2026-10-15
 */
//-- XML Bean 등록.
public class EgovAuthConvertKakaoAdapterImpl implements ClientAuthConvertAdapter {
    private static final Logger LOGGER = LoggerFactory.getLogger(EgovAuthConvertKakaoAdapterImpl.class);

    @Autowired
    private RestfulUtil restfulUtil;

    @Autowired
    private OIDCProviderConfig config;

    @Autowired
    private RoleHierarchy roleHierarchy;

    /**MemberService */
    @Resource(name="memberService")
    private EgovMemberService memberService;
    @Override
    public Object buildAuthenticationUsingToken(OIDCTokenTransferObject tto) throws TokenConvertException {
        //-- sub 값을 추출하기 위해 ID Token을 Parsing...
        //-- ID Token Parsing (Extract ID Info.)
        Map<String, Claim> idTokenClaims = OIDCUtil.parseJwtPayload(tto.getIdToken());
        if (idTokenClaims == null || idTokenClaims.isEmpty()){
            LOGGER.error("Parsing id token has failed.");
            throw new TokenConvertException("Parsing id Token has failed.");
        }
        String userNm = idTokenClaims.get("nickname").asString();
        String sub = idTokenClaims.get("sub").asString();
        String userId = "Kakao_" + sub;

        //-- check user info in legacy DB.
        MemberVO paramVo = new MemberVO();
        paramVo.setId(userId);
        try {
            paramVo = this.memberService.getMemberOIDC(paramVo);
        } catch (Exception e) {
            LOGGER.error("failed to load member information in legacy.");
            throw new TokenConvertException("loading legacy member info has failed.");
        }

        //-- Naver 인증 사용자는 무조건 일반 사용자로 정의.
        List<String> clientRoleLst = new ArrayList<String>();
        clientRoleLst.add("ROLE_USER");
        //-- Example : 본 레거시 클라이언트는 하나의 계정에 하나의 Role만 대응하기로 DB Scheme이 작성되어 있다. (실무 협의 및 정의가 필요한 사항)
        String authCode;
        try {
            authCode = this.memberService.getCode(clientRoleLst.get(0));
        } catch (Exception e) {
            LOGGER.error("failed to load code in legacy.");
            throw new TokenConvertException("loading legacy code has failed.");
        }
        if (paramVo == null || paramVo.getId().isEmpty()){
            //-- 신규 IDP 인증 사용자 : 토큰 속성 정보를 레거시 DB에 삽입하는 것으로 정의되었다고 가정. (실무 협의 및 정의가 필요한 사항)
            LOGGER.info("new user insert:{}", userId);
            paramVo = new MemberVO();
            paramVo.setId(userId);
            paramVo.setEmail("");
            paramVo.setPassword("kakao_" + sub);
            paramVo.setName(userNm);
            paramVo.setMngrSe(authCode);
            try {
                this.memberService.insertMember(paramVo);
            } catch (Exception e) {
                LOGGER.error("failed to insert user info. in legacy.");
                throw new TokenConvertException("create user info. has failed.");
            }
        }else{
            //-- Example : 기존 사용자의 경우 IDP의 권한으로만 업데이트 하기로 정의한 것으로 가정. (실무 협의 및 정의가 필요한 사항)
            paramVo.setMngrSe(authCode);
            try {
                this.memberService.updateMember(paramVo);
            } catch (Exception e) {
                LOGGER.error("failed to update user info. in legacy.");
                throw new TokenConvertException("update user info. has failed.");
            }
        }
        //-- extract user authorities in legacy session.
        List<GrantedAuthority> authorities = new ArrayList<GrantedAuthority>();
        List<EgovMap> authorityLst;
        try {
            authorityLst = this.memberService.getAuthority(paramVo);
            for (EgovMap m : authorityLst){
                authorities.add(new SimpleGrantedAuthority(String.valueOf(m.get("authority"))));
            }
        } catch (Exception e) {
            LOGGER.error("failed to load member authorities in legacy.");
            throw new TokenConvertException("loading legacy member authorities has failed.");
        }

        //-- ROLE_ADMIN을 넣으면 ROLE_USER, ROLE_RESTRICTED 등을 추출하여 리턴
        //-- Egov framework는 최 상위 권한뿐만 아니라 모든 권한을 세션에 넣고 동작한다.
        //-- 이는 레거시 어플리케이션의 세션 구조마다 다르다. (실무 협의 및 정의가 필요한 사항)
        Collection<? extends GrantedAuthority> reachableAuthorities = roleHierarchy.getReachableGrantedAuthorities(authorities);
        EgovUserDetails userDetails = new EgovUserDetails(userId, paramVo.getPassword(), true, paramVo);
        return new UsernamePasswordAuthenticationToken(userDetails, tto, reachableAuthorities);
    }
}
